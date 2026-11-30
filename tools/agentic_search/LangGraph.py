import os
import subprocess
import json
import re
import csv
import time
from typing import TypedDict, List, Annotated, Optional
from langgraph.graph import StateGraph, END
from langgraph.graph.message import add_messages
from langgraph.prebuilt import ToolNode
from langchain_core.messages import BaseMessage, AIMessage, ToolMessage
from langchain_core.tools import tool
from tools.agentic_search.CodeExplorer import CodeExplorer
from tools.agentic_search.DiagnosisAgent import DiagnosisAgent
from tools.agentic_search.Plausibility import Plausibility
from tools.agentic_search.Benchmarking import Benchmarking
from tools.agentic_search.ReflectionAgent import ReflectionAgent
from tools.agentic_search.log_utils import get_logger

MAX_DIAGNOSIS_STEPS = 10
MAX_OPTIMIZATION_ROUNDS = 2
MAX_PLAUSIBILITY_ATTEMPTS = 3
# Shared logger for workflow
logger = get_logger()


class AgentState(TypedDict):
    task: dict
    messages: Annotated[List[BaseMessage], add_messages]
    status: str
    plausibility_attempts: int
    final_patch: Optional[str]
    final_diff_content: Optional[str]  # Used to track previous changes
    plausibility_log: str  # Build/test error logs for repair
    diagnosis_steps: int  # Track total DiagnosisAgent steps per task
    normalized_performance_score: Optional[float]  # Benchmark result
    optimization_round: int
    diagnosis_report: Optional[str]  # JSON string of the latest diagnosis result
    reflection_report: Optional[str]  # JSON string of the latest reflection result
    builderror_count: int  # Count of build errors in current round
    testerror_count: int  # Count of test errors in current round
    round_start_time: Optional[float]
    tool_calls: int  # Total tool calls issued by DiagnosisAgent in current round
    tool_error_steps: int  # Number of Diagnosis steps that encountered at least one tool error

code_explorer = CodeExplorer(project_root=".")
plausibility = Plausibility()
benchmarking = Benchmarking()

# Note: diagnosis_agent will be created after tools are defined
# to avoid circular import issues

# --- Tool Node (wrap CodeExplorer methods as LangChain tools) ---
@tool
def list_files(directory: str = ".") -> str:
    """
    Lists files and directories in a given sub-directory of the project.
    
    Args:
        directory: The directory path relative to project root (default: ".")
    
    Returns:
        A newline-separated list of files and directories, or an error message.
    """
    return code_explorer.list_files(directory)

@tool
def list_module_layout() -> str:
    """
    Lists the top-level module/layout structure of the current project root.
    
    This helps the agent understand how the repository is organized (e.g., Maven modules).
    """
    return code_explorer.list_module_layout()

@tool
def list_java_symbols(file_path: str) -> str:
    """
    Lists Java classes/interfaces/enums and method signatures declared in a given file.
    
    Args:
        file_path: The file path relative to project root (must be a .java file).
    """
    return code_explorer.list_java_symbols(file_path)
@tool
def list_module_layout() -> str:
    """
    Lists the top-level module/layout structure of the current project root.
    
    This helps the agent understand how the repository is organized (e.g., Maven modules
    like 'presto-main', 'presto-spi', etc.).
    """
    return code_explorer.list_module_layout()

@tool
def read_file(file_path: str) -> str:
    """
    Reads the content of a specific file within the project.
    
    Args:
        file_path: The file path relative to project root (e.g., "src/main/java/MyClass.java")
    
    Returns:
        The file content as a string, or an error message if the file is not found or outside project directory.
    """
    return code_explorer.read_file(file_path)

@tool
def find_definition(symbol_name: str) -> str:
    """
    Finds definitions of a class, interface, enum, or method using grep.
    Searches for patterns like "class SymbolName", "interface SymbolName", etc.
    
    Args:
        symbol_name: The name of the symbol to search for (e.g., "RecordHeaders", "remove")
    
    Returns:
        Matching lines with file paths and line numbers, or "Info: No results found."
    """
    return code_explorer.find_definition(symbol_name)

@tool
def find_usages(symbol_name: str) -> str:
    """
    Finds where a symbol is used using grep -F (fixed string search).
    This is faster than regex and finds all occurrences of the symbol name.
    
    Args:
        symbol_name: The symbol name to search for (e.g., "RecordHeaders", "remove")
    
    Returns:
        Matching lines with file paths and line numbers, or "Info: No results found."
    """
    return code_explorer.find_usages(symbol_name)

@tool
def find_files_with_annotation(annotation: str) -> str:
    """
    Finds lines containing a specific annotation (e.g., '@Test', '@Benchmark').
    Searches case-insensitively for the annotation followed by a space or parenthesis.
    
    Args:
        annotation: The annotation to search for (e.g., "Test", "Benchmark", "Override")
    
    Returns:
        Matching lines with file paths and line numbers, or "Info: No results found."
    """
    return code_explorer.find_files_with_annotation(annotation)

@tool
def find_file_by_name(filename: str) -> str:
    """
    Finds the first file in the project that matches the given filename.
    Uses case-insensitive matching (e.g., "ProducerStateManagerTest.java").
    
    Args:
        filename: The filename to search for (e.g., "RecordHeadersTest.java")
    
    Returns:
        The relative path to the file if found, or an info message if not found.
    """
    return code_explorer.find_file_by_name(filename)

@tool
def edit_code(file_path: str, search: str, replace: str) -> str:
    """
    Edit a file by **code block search & replace**, using the CodeExplorer's edit_code method.

    - Provide the original `search` code block you want to replace (copied from a recent `read_file` call).
    - Provide the `replace` code block to insert instead.
    - The tool will replace the **first occurrence** of `search` with `replace`
      and leave the rest of the file unchanged.

    Args:
        file_path: The file path relative to project root.
        search: The exact code block to be replaced.
        replace: The new code block to insert.

    Returns:
        "OK: Replaced first occurrence of the specified code block." on success,
        or an error message if the file is invalid or the search block is not found.
    """
    return code_explorer.edit_code(file_path, search, replace)

all_tools = [
    list_files,
    list_module_layout,
    list_java_symbols,
    read_file,
    find_definition,
    find_usages,
    find_files_with_annotation,
    find_file_by_name,
    edit_code,
]

# DiagnosisAgent now has access to all tools including edit_code
diagnosis_tools = [
    list_files,
    list_module_layout,
    list_java_symbols,
    read_file,
    find_definition,
    find_usages,
    find_files_with_annotation,
    find_file_by_name,
    edit_code,
]

# Create ToolNode for diagnosis agent
tool_node_for_diagnosis = ToolNode(diagnosis_tools)

# Create agents with tools (after tools are defined to avoid circular import)
diagnosis_agent = DiagnosisAgent(tools=diagnosis_tools, temperature=0.3)
reflection_agent = ReflectionAgent(temperature=0.3)

def reset_repo(project_root, dev_commit, initial_files):
    try:
        subprocess.run(["git", "reset", "--hard", dev_commit], cwd=project_root, check=True, capture_output=True)
        subprocess.run(["git", "clean", "-fdx"], cwd=project_root, check=True, capture_output=True)
        subprocess.run(["git", "reset", "HEAD~1"], cwd=project_root, check=True, capture_output=True)
        subprocess.run(["git", "restore", "--staged", *list(initial_files)], cwd=project_root, check=True, capture_output=True)
        subprocess.run(["git", "restore", *list(initial_files)], cwd=project_root, check=True, capture_output=True)
    except subprocess.CalledProcessError:
        pass

def setup_node(state: AgentState):
    task = state["task"]
    diagnosis_agent.reset()
    reflection_agent.reset()
    code_explorer.project_root = task["project_root"]
    reset_repo(task['project_root'], task['dev_commit'], task['initial_files'])
    now = time.time()
    return {
        "messages": [],
        "status": "SETUP_COMPLETE",
        "plausibility_attempts": 0,
        "diagnosis_steps": 0,
        "optimization_round": 1,
        "normalized_performance_score": None,
        "diagnosis_report": None,
        "reflection_report": None,
        "builderror_count": 0,
        "testerror_count": 0,
        "final_patch": None,
        "final_diff_content": None,
        "plausibility_log": "",
        "round_start_time": now,
        "tool_calls": 0,
        "tool_error_steps": 0,
    }

def diagnosis_node(state: AgentState):
    print("\n[DEBUG] Entrato in Diagnosis Node")
    logger.info("\n=== Diagnosis Node ===")
    optimization_round = state.get('optimization_round', 1)
    diagnosis_steps = state.get("diagnosis_steps", 0)
    messages = state.get("messages", [])

    # Round 2 subsequent calls (tool loop) or Round 1: Increment diagnosis steps to avoid infinite tool loops
    steps = diagnosis_steps + 1
    logger.info(f"  --> Diagnosis step #{steps} (Round {optimization_round})")
    
    # Delegate to DiagnosisAgent (round 1 or round 2 tool loop)
    result = diagnosis_agent.execute(state)

    print(f"[DEBUG] L'agente ha prodotto {len(result.get('messages', []))} messaggi")
    
    # Persist updated step count and tool call stats back into state
    if isinstance(result, dict):
        result["diagnosis_steps"] = steps
        # If the last message was a ToolMessage, count one tool step
        last_msg = messages[-1] if messages else None
        if isinstance(last_msg, ToolMessage):
            result["tool_calls"] = state.get("tool_calls", 0) + 1
            tool_content = last_msg.content
            if isinstance(tool_content, str) and tool_content.strip().startswith("Error:"):
                result["tool_error_steps"] = state.get("tool_error_steps", 0) + 1
    return result

def _truncate_log(log: str, max_length: int = 5000) -> str:
    """
    Truncate a log string to reduce token usage.
    Keeps the last max_length characters (most recent errors are usually more relevant).
    """
    if not log or len(log) <= max_length:
        return log
    return f"... [truncated, showing last {max_length} chars]\n{log[-max_length:]}"


def plausibility_node(state: AgentState):
    logger.info("\n=== Plausibility Check Node ===")
    unittest_file_path = state['task'].get('unittest_file')
    if not unittest_file_path:
        # If there is no unit test file, there is nothing plausibility can do.
        # Mark as FAILED_SETUP and increment attempts once so routing can terminate.
        current_attempts = state.get('plausibility_attempts', 0) + 1
        logger.info(">>> No unit test file configured for this task. Marking as FAILED_SETUP.")
        return {
            "status": "FAILED_SETUP",
            "plausibility_log": "No unit test file.",
            "plausibility_attempts": current_attempts,
        }
    
    optimization_round = state.get('optimization_round', 1)
    status, log, diff_content, patch_path = plausibility.execute(
        state['task']['project'], state['task']['project_root'], state['task']['id'],
        state['task']['initial_files'], unittest_file_path, optimization_round
    )
    
    # Increment attempts here to ensure it persists in state
    current_attempts = state.get('plausibility_attempts', 0) + 1
    
    # Count build and test errors from the log
    builderror_count = state.get('builderror_count', 0)
    testerror_count = state.get('testerror_count', 0)
    
    # Update error counters based on the more specific status from Plausibility
    if status == "BUILD_FAILED":
        builderror_count += 1
    elif status == "TEST_FAILED":
        testerror_count += 1

    logger.info(f">>> Check Result: {status} (Attempt {current_attempts})")
    if status in ("BUILD_FAILED", "TEST_FAILED"):
        logger.info(">>> Failure Log (Tail):")
        logger.info(log[-500:] if log else "No log")

    # Truncate log to reduce token usage (keep last 5000 chars for most recent errors)
    MAX_LOG_LENGTH = 5000
    truncated_log = _truncate_log(log, MAX_LOG_LENGTH) if log else ""

    return {
        "status": status, 
        "plausibility_log": truncated_log, 
        "final_patch": patch_path, 
        "final_diff_content": diff_content,
        "plausibility_attempts": current_attempts,
        "builderror_count": builderror_count,
        "testerror_count": testerror_count
    }


def benchmark_node(state: AgentState):
    """Run benchmark after plausible patch."""
    logger.info("\n=== Benchmark Node ===")
    task = state['task']
    patch_path = state.get('final_patch')
    current_attempt = state.get('plausibility_attempts', 1)
    
    if not patch_path:
        return {
            "status": "BENCHMARK_FAILED",
            "normalized_performance_score": 0.0
        }

    normalized_score, error = benchmarking.execute(task, patch_path, current_attempt)
    if error:
        logger.warning(f">>> Benchmark failed: {error}")
        return {
            "status": "BENCHMARK_FAILED",
            "normalized_performance_score": None,
        }

    logger.info(f">>> Benchmark complete. Normalized score: {normalized_score:.4f}")
    return {
        "status": "BENCHMARKED",
        "normalized_performance_score": normalized_score,
    }

def reflection_node(state: AgentState):
    """Generate round-level reflection after each benchmark and store lessons in state."""
    logger.info("\n=== Reflection Node ===")
    try:
        # Build a compact view of the current round for the ReflectionAgent
        task = state.get("task", {}) or {}
        reflection_input = {
            "status": state.get("status"),
            "normalized_performance_score": state.get("normalized_performance_score"),
            "plausibility_log": state.get("plausibility_log", ""),
            "optimization_round": state.get("optimization_round", 1),
            "plausibility_attempts": state.get("plausibility_attempts"),
            "builderror_count": state.get("builderror_count"),
            "testerror_count": state.get("testerror_count"),
            "task": {
                "id": task.get("id"),
                "project": task.get("project"),
                "initial_files": task.get("initial_files"),
            },
            "messages": state.get("messages", []),
        }

        reflection = reflection_agent.execute(reflection_input) or {}
    except Exception as e:
        logger.warning(f"ReflectionAgent execution failed: {e}")
        reflection = {}

    # Log brief summary if possible
    try:
        impl_lessons = reflection.get("implementation_lessons") or []
        perf_lessons = reflection.get("performance_lessons") or []
        impl_count = len(impl_lessons) if isinstance(impl_lessons, list) else 0
        perf_count = len(perf_lessons) if isinstance(perf_lessons, list) else 0
        logger.info(f"Reflection summary: {impl_count} implementation lessons, {perf_count} performance lessons")
    except Exception:
        logger.info("Reflection summary: <unstructured>")

    current_round = state.get("optimization_round", 1)

    # Persist reflection to a local JSONL file for potential future long-term memory use
    try:
        status = state.get("status")
        raw_score = state.get("normalized_performance_score")
        if status == "BENCHMARKED" and isinstance(raw_score, (int, float)):
            round_score = float(raw_score)
        else:
            round_score = None

        reflection_record = {
            "task_id": state.get("task", {}).get("id"),
            "round": current_round,  # Record the round that just completed
            "normalized_performance_score": round_score,
            "reflection": reflection,
        }
        reflections_path = os.path.join(
            os.path.dirname(os.path.abspath(__file__)),
            "reflections.jsonl",
        )
        with open(reflections_path, "a", encoding="utf-8") as f:
            f.write(json.dumps(reflection_record, ensure_ascii=False) + "\n")
        logger.info(f"✓ Appended reflection to {reflections_path}")
    except Exception as e:
        logger.warning(f"Failed to append reflection to reflections.jsonl: {e}")

    # Store the full reflection JSON as a string in AgentState
    # Include round number in the reflection JSON for reference
    try:
        reflection_with_round = reflection.copy() if isinstance(reflection, dict) else {}
        reflection_with_round["round"] = current_round
        reflection_json = json.dumps(reflection_with_round, ensure_ascii=False)
    except Exception:
        reflection_json = None

    # Collect runtime statistics and write to CSV
    try:
        task_id = state.get("task", {}).get("id", "unknown")
        # Get model name from diagnosis_agent (all agents use the same model)
        model_name = "gpt-4o-mini"

        speedup = state.get("normalized_performance_score")
        speedup_str = f"{speedup:.2f}" if speedup is not None else ""
        builderror_count = state.get("builderror_count", 0)
        testerror_count = state.get("testerror_count", 0)
        tool_calls = state.get("tool_calls", 0)
        tool_error_steps = state.get("tool_error_steps", 0)
        # Round timing for this round
        round_start = state.get("round_start_time")
        now = time.time()
        round_time_sec = now - round_start if isinstance(round_start, (int, float)) else None
        
        # Write to CSV
        csv_path = os.path.join(
            os.path.dirname(os.path.abspath(__file__)),
            "runtime_stats.csv"
        )
        file_exists = os.path.exists(csv_path)
        with open(csv_path, "a", newline="", encoding="utf-8") as f:
            writer = csv.writer(f)
            if not file_exists:
                writer.writerow([
                    "task",
                    "model",
                    "round",
                    "speedup",
                    "builderror_count",
                    "testerror_count",
                    "round_time_sec",
                    "tool_calls",
                    "tool_error_steps",
                ])
            writer.writerow([
                task_id,
                model_name,
                current_round,
                speedup_str,
                builderror_count,
                testerror_count,
                f"{round_time_sec:.4f}" if isinstance(round_time_sec, (int, float, float)) else "",
                tool_calls,
                tool_error_steps,
            ])
        logger.info(f"✓ Appended runtime stats to {csv_path}")
    except Exception as e:
        logger.warning(f"Failed to write runtime stats to CSV: {e}")

    logger.info(f">>> Completed optimization round {current_round}.")
    new_round = current_round + 1

    # If we are about to start a new diagnosis round (e.g., round 2),
    # reset the repo once here so DiagnosisAgent keeps its full conversation.
    try:
        if new_round <= MAX_OPTIMIZATION_ROUNDS:
            task = state.get("task", {}) or {}
            project_root = task.get("project_root")
            dev_commit = task.get("dev_commit")
            initial_files = task.get("initial_files", [])
            if project_root and dev_commit:
                reset_repo(project_root, dev_commit, initial_files)
                logger.info(f"--- Code reset complete before starting round {new_round} ---")
    except Exception as e:
        logger.warning(f"Failed to reset repo before round {new_round}: {e}")


    return {
        "reflection_report": reflection_json,
        "optimization_round": new_round,
        # Per-round counters and status are reset here instead of in diagnosis_node
        "builderror_count": 0,
        "testerror_count": 0,
        "normalized_performance_score": None,
        "status": "SETUP_COMPLETE",
        "diagnosis_report": None,
        "plausibility_attempts": 0,
        "final_patch": None,
        "final_diff_content": None,
        "plausibility_log": "",
        "round_start_time": time.time(),
        "diagnosis_steps": 0,
        "tool_calls": 0,
        "tool_error_steps": 0,
    }

def should_continue_diagnosis(state: AgentState) -> str:
    """Decides if DiagnosisAgent needs to call tools or is done."""
    messages = state.get('messages', [])
    
    # Global step limit per task to avoid infinite loops
    steps = state.get("diagnosis_steps", 0)
    if steps >= MAX_DIAGNOSIS_STEPS:
        logger.info(f"  --> Max diagnosis steps reached ({steps} >= {MAX_DIAGNOSIS_STEPS}). Going to Plausibility Check.")
        return "check_plausibility"
    
    # Check if there's a tool error that needs retry
    has_tool_error = False
    if messages:
        last_msg = messages[-1]
        if isinstance(last_msg, ToolMessage):
            tool_content = last_msg.content
            if isinstance(tool_content, str) and tool_content.strip().startswith("Error:"):
                has_tool_error = True
                logger.info("  --> Tool error detected in last message")
    
    # If there's a tool error but no new tool calls, retry within the global step budget
    if has_tool_error:
        logger.info("  --> Tool error detected without new tool calls. Retrying diagnosis loop (counted in diagnosis_steps).")
        return "diagnose"
    
    # Check for tool calls in the most recent AIMessage
    last_msg = messages[-1] if messages else None
    if isinstance(last_msg, AIMessage) and last_msg.tool_calls:
        logger.info(f"  --> DiagnosisAgent requesting {len(last_msg.tool_calls)} tool calls")
        return "use_diag_tools"
    
    # If last message is a ToolMessage, continue the diagnosis loop to process the tool result
    if isinstance(last_msg, ToolMessage):
        logger.info("  --> Tool execution complete. Continuing diagnosis loop to process tool result.")
        return "diagnose"
    
    # Check for Completion Status
    if state.get("status") == "DIAGNOSIS_COMPLETE":
        logger.info("  --> Diagnosis Complete. Going to Plausibility Check.")
        return "check_plausibility"
    
    # If no tool calls and no explicit completion, assume done and go to plausibility
    logger.info("  --> Diagnosis ended without explicit completion. Assuming done, going to Plausibility Check.")
    return "check_plausibility"

# should_continue_developer removed - DiagnosisAgent now handles code implementation


def route_after_plausibility(state: AgentState) -> str:
    status = state['status']
    if status == "PLAUSIBLE":
        logger.info(">>> Patch is plausible. Routing to Benchmark.")
        return "benchmark"
    if status == "FAILED_SETUP":
        # Nothing more we can do in plausibility (e.g., missing unittest file).
        logger.info(">>> Plausibility FAILED_SETUP (e.g., no unittest). Routing directly to Reflection.")
        return "reflect"
    
    # Attempts are already incremented in the node
    attempts = state.get('plausibility_attempts', 0)
    if attempts >= MAX_PLAUSIBILITY_ATTEMPTS:
        logger.info(">>> Max attempts reached. Ending task (Failure). Routing to Reflection.")
        return "reflect"
    
    logger.info(">>> Retrying... Routing to Diagnosis with error log.")
    return "diagnose"

def route_after_benchmark(state: AgentState) -> str:
    """After each benchmark, always route to Reflection to record round lessons."""
    logger.info(">>> Routing to Reflection after benchmark.")
    return "reflect"


def route_after_reflection(state: AgentState) -> str:
    """Route after reflection: either start next diagnosis round or end."""
    optimization_round = state.get('optimization_round', 1)

    # After reflection, optimization_round has been incremented to the NEXT round
    # So if it's 2, we should start round 2; if it's 3, we've completed all rounds
    if optimization_round <= MAX_OPTIMIZATION_ROUNDS:
        logger.info(f">>> Round {optimization_round - 1} reflection complete. Starting Round {optimization_round} diagnosis.")
        return "diagnose"
    else:
        logger.info(f">>> Round {optimization_round - 1} reflection complete. All rounds finished. Ending task.")
        return "end"

workflow = StateGraph(AgentState)
workflow.add_node("setup", setup_node)
workflow.add_node("diagnose", diagnosis_node)
workflow.add_node("execute_diagnosis_tools", tool_node_for_diagnosis)
workflow.add_node("check_plausibility", plausibility_node)
workflow.add_node("benchmark", benchmark_node)
workflow.add_node("reflect", reflection_node)

workflow.set_entry_point("setup")
workflow.add_edge("setup", "diagnose")
workflow.add_conditional_edges("diagnose", should_continue_diagnosis, {
    "use_diag_tools": "execute_diagnosis_tools",
    "check_plausibility": "check_plausibility",
})
workflow.add_edge("execute_diagnosis_tools", "diagnose")
workflow.add_conditional_edges("check_plausibility", route_after_plausibility, {
    "benchmark": "benchmark",
    "reflect": "reflect",
    "diagnose": "diagnose",
})


workflow.add_conditional_edges("benchmark", route_after_benchmark, {
    "reflect": "reflect",
})

workflow.add_conditional_edges("reflect", route_after_reflection, {
    "diagnose": "diagnose",
    "end": END,
})


app = workflow.compile()

# --- Main Execution Logic ---
if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="Run LangGraph workflow for PerfOpt tasks.")
    parser.add_argument(
        "--project_root",
        required=True,
        help="Path to the project root, e.g. ../Java_repos/kafka",
    )
    parser.add_argument(
        "--dataset_root",
        required=True,
        help="Path to the Dataset/PerfOpt/<project> directory containing task JSONs.",
    )
    parser.add_argument(
        "--task_id",
        required=False,
        help="Optional: run only the specified task id (exact match to 'id' field in JSON).",
    )
    args = parser.parse_args()

    project_root = args.project_root
    dataset_root = args.dataset_root
    only_task_id = args.task_id

    all_json_files = [os.path.join(dataset_root, f) for f in os.listdir(dataset_root) if f.endswith('.json')]

    all_final_states = []

    for json_path in all_json_files:
        # Skip derived files like *_bench.json, *_prof_temp.json, etc.
        base_name = os.path.basename(json_path)
        if '_' in os.path.splitext(base_name)[0]:
            continue
        
        try:
            with open(json_path, 'r') as f:
                task_row = json.load(f)
        except Exception as e:
            logger.warning(f"Skipping {json_path}, failed to load JSON: {e}")
            continue
        
        # Skip if task_row is not a dict (e.g., if it's a list like JMH results)
        if not isinstance(task_row, dict):
            logger.warning(f"Skipping {json_path}, JSON is not a dict (got {type(task_row).__name__})")
            continue
        
        task_id = task_row.get('id')
        if only_task_id and task_id != only_task_id:
            continue
        project = task_row.get('repository')
        
        # Skip tasks without baseline benchmark JSON (org JMH results)
        bench_json_path = os.path.join(dataset_root, f"{task_id}_bench.json")
        if not os.path.exists(bench_json_path):
            logger.warning(f"Skipping task {task_id}: baseline benchmark JSON not found at {bench_json_path}")
            continue
        
        patch_candidate = os.path.join("plausible_patches", str(project or ""), f"{task_id}.diff")
        if os.path.exists(patch_candidate):
            logger.info(f"Skipping task {task_id}: plausible patch already exists at {patch_candidate}")
            continue
        initial_files_str = str(task_row.get('source_code', '') or '').strip()
        if not initial_files_str:
            logger.warning(f"Skipping task {task_id}, 'source_code' empty.")
            continue

        # # Load profiler data from _prof file if it exists
        # runtime_profile = task_row.get('runtime_profile')  # Try JSON first
        # prof_path = os.path.join(dataset_root, f"{task_id}_prof")
        # if not runtime_profile and os.path.exists(prof_path):
        #     try:
        #         with open(prof_path, 'r', encoding='utf-8') as f:
        #             runtime_profile = f.read()
        #         logger.info(f"Loaded profiler data from {prof_path} for task {task_id}")
        #     except Exception as e:
        #         logger.warning(f"Failed to load profiler data from {prof_path}: {e}")
        #         runtime_profile = None

        full_task = {
            "id": task_id,
            "dev_commit": task_row.get('dev_commit_hash'),
            "project": project,
            "project_root": project_root,
            "initial_files": initial_files_str.split(),
            "unittest_file": task_row.get('unittest'),
            "jmh_path": task_row.get('jmh_path'),
            "jmh_case": task_row.get('jmh_case'),
            # "runtime_profile": runtime_profile
        }
        inputs = {"task": full_task}
        final_state = app.invoke(inputs, config={"recursion_limit": 100})
        logger.info(f"\n================ GRAPH EXECUTION FINISHED FOR {task_id} ================")
        logger.info(f"Final Status: {final_state.get('status')}")
