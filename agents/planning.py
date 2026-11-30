import json
import random
import logging
import javalang
from langchain_core.messages import HumanMessage, AIMessage, ToolMessage
from tools.agentic_search.planning_graph import agent
import os
import javalang
import re

from tools.extractorTool import get_method_end_line, strip_annotations_and_nonstandard_generics


# log file for PlanningAgent
logger = logging.getLogger("PlanningAgent")
os.makedirs("logs", exist_ok=True)
_handler = logging.FileHandler("logs/planning_agent.log", mode="w")
_handler.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
logger.addHandler(_handler)


RECURSION_LIMIT = 400

RXJAVA = 0
LOG4J = 0
KAFKA = 0
TDIGEST = 0
STREAMALG = 1


if RXJAVA:
    ORIGINAL_BENCHMARK_DIR = "RxJava/src/jmh/java/io/reactivex/rxjava3" 
elif LOG4J:
    ORIGINAL_BENCHMARK_DIR = "logging-log4j2-rel-2.25.4/log4j-perf-test/src/main/java/org/apache/logging/log4j/perf/jmh" 
elif KAFKA:
    ORIGINAL_BENCHMARK_DIR = "kafka-4.0.2/jmh-benchmarks/src/main/java/org/apache/kafka/jmh"
elif TDIGEST:
    ORIGINAL_BENCHMARK_DIR = "t-digest-t-digest-3.2/src/test"
elif STREAMALG:
    ORIGINAL_BENCHMARK_DIR = "streamalg/src/main/java/benchmarks"
    

class PlanningAgent:
    def __init__(self):
        pass

    def run(self, methods: list, project_path: str, random_planner: bool) -> tuple[list, int, int]:

        total_in = 0
        total_out = 0
    
        
        if random_planner:
            print("\033[1;33m[Planning]\033[0m Randomly selecting methods...")
            logger.info(f"Randomly selecting methods...")
            return random.sample(methods, min(len(methods), 3))

        print(f"[Planning Agent] Starting Agentic Search in: {project_path}\n")
        logger.info(f"Starting Agentic Search in: {project_path}")

        print(f"--- [Exploring phase] ---")
        logger.info(f"--- [1] [Exploring phase] ---")

        initial_prompt_exploring = f"""
        You are a Software Architect exploring a Java codebase at: {project_path}.
        Your goal is to identify the top 10 'Performance Hotspots' areas (packages or specific folders).

        Focus on areas that likely contain:
        1. Core computational logic (algorithms, data processing).
        2. High-traffic infrastructure (network, I/O, buffers).
        3. Complex state management (concurrency, custom collections).

        DO NOT select specific methods yet. 
        Use the tools to explore the directory structure and read a few class headers if necessary to understand the responsibility of each package.
        Do not give rushed answers. If you have doubts, explore further using the tools.

        NB: Ignore benchmark folders like '{ORIGINAL_BENCHMARK_DIR}'.

        IMPORTANT: You MUST avoid selecting "internal engine" areas that are too difficult to benchmark in isolation (e.g., internal queues, atomic management, serialization logic).
        Instead, focus on areas that contain high-level logic that can be meaningfully benchmarked.

        FINAL REQUIREMENT:
        Return EXCLUSIVELY a JSON object with a list of areas:
        {{
        "hotspots": [
            {{"path": "src/main/java/org/example/core", "reason": "Contains the main processing loop"}},
            {{"path": "src/main/java/org/example/utils", "reason": "Custom serialization logic found here"}}
        ]
        }}
        """

        exploring_inputs = {
            "messages": [HumanMessage(content=initial_prompt_exploring)],
            "project_path": project_path,
        }


        exploration_result = ""

        for output in agent.stream(exploring_inputs, config={"recursion_limit": RECURSION_LIMIT}):
            msg = exploring_inputs.get('messages', [])
            logger.info(f"prompt: {msg[-1].content if msg else 'N/A'}")
            logger.info(f"directory to explore: {exploring_inputs.get('project_path', 'No path provided')}")
            for node_name, state_update in output.items():
                logger.info(f"[Node: {node_name}]")
                logger.info(f"Agent state update: {state_update}")

                if "messages" in state_update:
                    last_msg = state_update["messages"][-1]

                    if isinstance(last_msg, AIMessage):
                        # token usage
                        usage = last_msg.response_metadata.get("token_usage", {})
                        token_in = usage.get("prompt_tokens", 0)
                        token_out = usage.get("completion_tokens", 0)
                        logger.info(f"Tokens used - In: {token_in}, Out: {token_out}")
                        total_in += token_in
                        total_out += token_out

                        if last_msg.tool_calls:
                            for tc in last_msg.tool_calls:
                                logger.info(f"- TOOL CALL: {tc['name']} Args: {tc['args']}")
                        else:
                            logger.info(f"[!!] AI RESPONSE: {last_msg.content}")
                            exploration_result = last_msg.content

                    elif isinstance(last_msg, ToolMessage):
                        content_preview = str(last_msg.content)[:200] + "..." if len(str(last_msg.content)) > 200 else last_msg.content
                        formatted_content = json.dumps(last_msg.content, indent=2)
                        logger.info(f"- TOOL RESULT: {last_msg.name} \n{formatted_content}")

        try:
            clean_json = exploration_result.strip()
            if "```json" in clean_json:
                clean_json = clean_json.split("```json")[1].split("```")[0].strip()
            elif "```" in clean_json:
                clean_json = clean_json.split("```")[1].split("```")[0].strip()
            
            hotspots_data = json.loads(clean_json) 
            logger.info(f"Number of selected areas: {len(hotspots_data.get('hotspots', []))}")
            logger.info(f"Selected areas: {json.dumps(hotspots_data, indent=2)}")
        
        except Exception as e:
            logger.error(f"Error in JSON parsing Phase 1: {e}")
            return [], total_in, total_out
        
        


        print(f"--- [Selection phase] ---")
        logger.info(f"--- [2] [Selection phase] ---")

        initial_prompt_selection = f"""
        PRIMARY OBJECTIVE: Select UP TO 100 methods. This is a strict upper limit — do not exceed 100.
        QUALITY OVER QUANTITY: Your goal is to identify only the most performance-critical methods. If you find fewer than 
        100 methods that meet the high-impact criteria, stop there. Do not include trivial methods just to reach the limit.

        You are a Java Performance Expert. Based on a preliminary exploration, the following areas 
        have been identified as critical:
        {json.dumps(hotspots_data, indent=2)}

        Your task is to dive deep into THESE SPECIFIC AREAS and select the most performance-critical 
        methods for JMH benchmarking. Aim for at least ~5-10 methods per hotspot.

        FILE DISCOVERY RULES:
        ONLY SELECT .java FILES. Only explore and report methods from files ending in .java, ignore all others.

        ---

        EXPLORATION APPROACH:
        1. For EACH hotspot, use 'list_files' to see the classes.
        2. Pick at least 3 candidate classes per hotspot and use 'read_file' to examine their methods.
        3. You have {RECURSION_LIMIT} tool calls available — spread them across ALL hotspots broadly 
        rather than going deep on just a few.
        4. Do NOT stop exploring after finding 20-30 methods. Keep reading files until you reach 
        120 verified methods. If you are below 120, keep exploring.

        ---

        SELECTION CRITERIA:
        1. **Public API Only:** Select only 'public' methods.
        - 'protected' or 'package-private' methods are allowed ONLY if the class is public AND 
            all arguments use public types.
        2. **Prefer "Work" over "Assembly":** Prioritize methods that perform actual computation, 
        data transformation, or scheduling logic. Exclude simple getters, setters, and constructors.
        3. **Target High-Level Callers:** Prefer the method that *calls* the logic over the method 
        that *is* the logic.
        4. **The "Instantiability" Rule:** Only select a method if ALL its arguments can be created 
        using public types or primitives (int, String, etc.). If any argument requires an internal 
        or package-private object, REJECT the method.
        

        SELECTION CATEGORIES — pick methods from all three:
        - **ALGORITHMIC COMPLEXITY**: Complex logic, loops, transformations (parsing, encoding, processing)
        - **CONCURRENCY & SYNCHRONIZATION**: Thread management, locks, shared resources, schedulers
        - **DATA MANAGEMENT**: Buffers, custom collections, caching

        ---

        EXCLUSION RULES (apply all of these):

        - Reject any class whose constructor or factory method requires 
        infrastructure-level objects that cannot be created without a running 
        runtime context.

        - Prefer classes that can be instantiated using only:
            - Primitive types (int, long, boolean, ...)
            - Standard Java types (String, List, Map, ...)
            - Simple value objects constructable inline
            - Public factory methods that require no external runtime state

        Path exclusions — reject any file path containing:
        - ".internal." / "/internal/"
        - ".impl." / "/impl/"
        - ".util.concurrent.atomic"

        Method exclusions — reject methods that:
        - Manage low-level internal state, serialization loops, or synchronization protocols
        - Represent terminal lifecycle events (close, shutdown, cancel, dispose)
        - Emit terminal reactive signals
        - Are purely internal cleanup or atomic management

        ---

        FILE DISCOVERY RULES (mandatory):
        1. NEVER assume a file path from a class name. Always verify with tools.
        2. Before adding any method to the final list:
        a) Use 'list_files' recursively to find the actual .java file.
        b) Use 'read_file' to confirm the exact method signature exists.
        3. If 'read_file' fails or the file is not found, do NOT include the method — explore elsewhere.
        4. If you are unsure about parameter types, you MUST read the file. Do not guess signatures.

        ---

        FINAL OUTPUT:
        Return EXCLUSIVELY a JSON array. No prose, no explanation, just the array:
        [
        {{"class_name": "...", "method_name": "...", "file_path": "...", "reason": "..."}}
        ]

        For overloaded methods, include parameter types in method_name to uniquely identify them
        (e.g., "flatMap(Publisher)" vs "flatMap(Function, int)").

        BEFORE RETURNING: Count your selected methods. 
        If fewer than 50, continue exploring.
        If more than 100, remove the least interesting methods (prefer removal of methods 
        that are similar to others already in the list).
        """

        

        history = [
            HumanMessage(content=f"A previous exploration identified these hotspots:\n{exploration_result}"),
            HumanMessage(content=initial_prompt_selection)
        ]

        inputs = {
            "messages": history,
            "project_path": project_path,
            "selected_methods": []
        }

        final_response = ""

        
        
        for output in agent.stream(inputs, config={"recursion_limit": RECURSION_LIMIT}):
            msg = inputs.get('messages', [])
            logger.info(f"prompt: {msg[-1].content if msg else 'N/A'}")
            logger.info(f"directory to explore: {inputs.get('project_path', 'No path provided')}")
            
            for node_name, state_update in output.items():
                logger.info(f"[Node: {node_name}]")
                logger.info(f"Agent state update: {state_update}")
                
                if "messages" in state_update:
                    last_msg = state_update["messages"][-1]

                    if isinstance(last_msg, AIMessage):
                        # token usage
                        usage = last_msg.response_metadata.get("token_usage", {})
                        token_in = usage.get("prompt_tokens", 0)
                        token_out = usage.get("completion_tokens", 0)
                        logger.info(f"Tokens used - In: {token_in}, Out: {token_out}")
                        total_in += token_in
                        total_out += token_out

                        if last_msg.tool_calls:
                            for tc in last_msg.tool_calls:
                                logger.info(f"-TOOL CALL: {tc['name']} Args: {tc['args']}")
                        else:
                            logger.info(f"[!!] AI RESPONSE: {last_msg.content}")
                            final_response = last_msg.content

                    elif isinstance(last_msg, ToolMessage):
                        content_preview = str(last_msg.content)[:200] + "..." if len(str(last_msg.content)) > 200 else last_msg.content
                        formatted_content = json.dumps(last_msg.content, indent=2)
                        logger.info(f"- TOOL RESULT: {last_msg.name} \n{formatted_content}")

        try:
            clean_json = final_response.strip()
            if "```json" in clean_json:
                clean_json = clean_json.split("```json")[1].split("```")[0].strip()
            elif "```" in clean_json:
                clean_json = clean_json.split("```")[1].split("```")[0].strip()
            
            hotspots_data = json.loads(clean_json)
            logger.info(f"Number of selected methods: {len(hotspots_data)}")
            logger.info(f"Selected methods: {json.dumps(hotspots_data, indent=2)}")
            final_methods = verify_and_format_methods(hotspots_data, project_path)
            logger.info(f"Final methods: {final_methods}")
            return final_methods, total_in, total_out
        
        except Exception as e:
            logger.error(f"Error in JSON parsing: {e}")
            return [], total_in, total_out
        


"""
TODO: discrepanza nella rappresentazione dei parametri per metodi con array:

Prima lista (LLM): combineLatestArray(ObservableSource[], Function) (L'LLM si aspetta un array di sorgenti).
Seconda lista (Estrattore): params: ['ObservableSource', 'Function']
-> devi assicurarti che il generatore di benchmark sappia che deve passare un array o una lista variabile di argomenti.
"""
def normalize_java_type(t: str) -> str:
    if not t:
        return ""
    
    # 1. Normalizza i varargs in array subito
    t = t.replace("...", "[]")

    # 2. Rimuove i generics (anche annidati)
    # Esempio: List<Map<String, T>> -> List
    while "<" in t and ">" in t:
        t = re.sub(r"<[^<>]*>", "", t)

    # 3. Rimuove wildcard e annotazioni residue
    t = t.replace("? super ", "").replace("? extends ", "")
    t = re.sub(r'@\w+', '', t)

    # 4. Estrae il nome base (senza package) ma PRESERVA le []
    # Esempio: io.reactivex.Observable[] -> Observable[]
    parts = t.strip().split('.')
    base_type = parts[-1]

    t = t.strip()

    # --- AGGIUNTA CRUCIALE ---
    # Se il tipo è una singola lettera maiuscola (tipico dei Generics come T, E, R)
    # o se è proprio "Object", normalizzali allo stesso valore per il confronto.
    if re.match(r"^[A-Z]$", t) or t == "Object":
        return "Object" 

    
    return base_type.strip()




def extract_param_types(signature: str):

    if "(" not in signature:
        return None

    content = signature.split("(", 1)[1].rsplit(")", 1)[0]

    params = []
    current = ""
    depth = 0

    for c in content:

        if c == "<":
            depth += 1

        elif c == ">":
            depth -= 1

        if c == "," and depth == 0:
            params.append(current.strip())
            current = ""
        else:
            current += c

    if current.strip():
        params.append(current.strip())

    return [normalize_java_type(p) for p in params]


def extract_method_name(signature):

    if "(" in signature:
        base = signature.split("(")[0]
    else:
        base = signature

    return base.split(".")[-1].strip()



"""
- verifies that the methods actually exists in the project
- format the methods in the right format
"""
def verify_and_format_methods(agent_methods, project_path):
    formatted_methods = []
    project_folder_name = os.path.basename(os.path.normpath(project_path))

    CONCRETE_TYPES = {'ClassDeclaration', 'EnumDeclaration', 'AnnotationDeclaration'}

    for item in agent_methods:
        raw_method_name = item.get("method_name", "")
        file_path = item.get("file_path", "")

        raw_method_name = item.get("method_name", "")
        file_path = item.get("file_path", "")

        # --- AGGIUNGI QUI IL CONTROLLO ---
        if not file_path.lower().endswith(".java"):
            print(f"\033[1;34m[Info] Skipping non-Java file: {file_path}\033[0m")
            logger.info(f"[Skipped] Not a Java file: {file_path}")
            continue

        # -------- Extract method name and params from LLM output
        target_method_name = extract_method_name(raw_method_name)
        raw_target_params = extract_param_types(raw_method_name)
        target_params = [normalize_java_type(p) for p in raw_target_params] if raw_target_params is not None else None

        # -------- Normalize file path
        if not os.path.isabs(file_path):
            if file_path.startswith(project_folder_name + os.sep):
                file_path = file_path[len(project_folder_name) + 1:]
            file_path = os.path.join(project_path, file_path)

        if not os.path.exists(file_path):
            print(f"\033[1;33m[Warning] File not found: {file_path}\033[0m")
            logger.info(f"[Warning] File not found: {file_path}")
            continue

        try:
            with open(file_path, "r", encoding="utf-8") as f:
                content = f.read()

            content = strip_annotations_and_nonstandard_generics(content)
            tree = javalang.parse.parse(content)
            package_name = tree.package.name if tree.package else "default"

            found = False
            for path_nodes, method_node in tree.filter(javalang.tree.MethodDeclaration):

                # -------- Salta se path_nodes è None o vuoto
                if not path_nodes:
                    continue

                # -------- Trova il tipo che racchiude il metodo
                enclosing_types = [
                    n for n in path_nodes
                    if type(n).__name__ in CONCRETE_TYPES
                ]

                # -------- Salta interfacce (e qualsiasi tipo non concreto)
                if not enclosing_types:
                    logger.info(f"[Skipped] No concrete enclosing type (likely interface or abstract): {method_node.name} in {file_path}")
                    continue

                enclosing_class = enclosing_types[0]

                # -------- Controlla il nome del metodo
                if method_node.name != target_method_name:
                    continue

                # -------- Estrai params dall'AST e normalizza
                current_params = []
                for p in method_node.parameters:
                    if hasattr(p.type, "name"):
                        type_name = p.type.name
                    else:
                        type_name = str(p.type)

                    dims_count = len(getattr(p.type, "dimensions", []) or [])
                    if getattr(p, "varargs", False):
                        dims_count += 1
                    if dims_count > 0:
                        type_name += "[]" * dims_count

                    current_params.append(normalize_java_type(type_name))

                # -------- Confronta i parametri
                if target_params is not None:
                    if len(target_params) != len(current_params):
                        continue

                    mismatch = False
                    for lp, cp in zip(target_params, current_params):
                        lp_clean = lp.strip().split('.')[-1]
                        cp_clean = cp.strip().split('.')[-1]
                        if lp_clean != cp_clean:
                            mismatch = True
                            break
                    if mismatch:
                        continue

                # -------- Tutto ok, costruisci l'entry
                class_name = enclosing_class.name
                param_str = ", ".join(current_params) if current_params else "NoArgs"
                signature = f"{class_name}.{method_node.name}({param_str})"
                start_line = method_node.position.line
                end_line = get_method_end_line(method_node)

                formatted_methods.append({
                    "package": package_name,
                    "class_name": class_name,
                    "class_full_name": f"{package_name}.{class_name}",
                    "method": method_node.name,
                    "signature": signature,
                    "params": current_params,
                    "source_file": file_path,
                    "start_line": start_line,
                    "end_line": end_line
                })

                found = True
                break

            if not found:
                print(f"\033[1;33m[Warning] Method not matched: {raw_method_name} in {file_path}\033[0m")
                logger.info(f"[Warning] Method not matched: {raw_method_name} in {file_path}")

        except Exception as e:
            print(f"\033[1;31m[Error] Failed to process {file_path}: {e}\033[0m")
            logger.error(f"Failed to process {file_path}: {e}")
            continue

    return formatted_methods