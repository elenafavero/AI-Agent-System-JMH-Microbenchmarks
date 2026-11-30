import json
import re
from tools.agentic_search.BaseAgent import BaseAgent
from tools.agentic_search.prompts import DIAGNOSIS_INITIAL_PROMPT, DIAGNOSIS_REPAIR_PROMPT, DIAGNOSIS_ERROR_REPAIR_PROMPT, DIAGNOSIS_REPAIR_PROMPT_NO_PROFILER
from langchain_core.messages import AIMessage, ToolMessage, HumanMessage
from langchain_core.tools import BaseTool
from tools.agentic_search.log_utils import get_logger

# Note: Tools are now defined in LangGraph.py using @tool decorator
# This file keeps the tool list for reference but tools are bound via ToolNode
MAX_TOOL_CALLS = 10
logger = get_logger()

def _convert_last_message_to_prompt_parts(last_message):
    """
    Convert the most recent message to plain text parts for LangChain models.
    """
    if isinstance(last_message, ToolMessage):
        tool_content = last_message.content
        if isinstance(tool_content, str) and tool_content.strip().startswith("Error:"):
            error_feedback = (
                f"Your last tool call failed with the following error:\n{tool_content}\n"
                "Please analyze the error and issue a new, corrected tool call or finalize diagnosis if sufficient."
            )
            return [{'text': error_feedback}]
        return [{'text': f"Tool result ({last_message.tool_call_id}):\n{tool_content}"}]
    else:
        return [{'text': last_message.content}]


class DiagnosisAgent(BaseAgent):
    """
    A conversational DiagnosisAgent that integrates into a LangGraph workflow.
    It maintains ONE chat session for the duration of a single task.
    Supports PARALLEL tool calling.
    Uses LangChain's create_agent for automatic tool management.
    """
    def __init__(self, tools=None, **kwargs):
        # Tools should be passed from LangGraph.py to avoid circular import
        # If tools is None, agent will be created without tools (tools will be handled by ToolNode)
        # We no longer force structured output here; DiagnosisAgent can still
        # return JSON via prompt instructions, but tool calling takes priority.
        super().__init__(tools=tools or [], **kwargs)
        self.max_tool_calls = MAX_TOOL_CALLS
        self.tool_calls_made = 0

    def reset(self):
        super().reset()
        self.tool_calls_made = 0

    def execute(self, state):
        """
        Executes one conversational turn for diagnosis.
        """
        logger.info("\n--- Running Diagnosis Node ---")
        
        messages = state['messages']
        task = state['task']
        new_message_for_history = None

        last_msg = messages[-1] if messages else None
        if isinstance(last_msg, ToolMessage):
            logger.info("--- DiagnosisAgent running internal tool loop... ---")
            prompt_parts = []
            # Limit to last 20 messages to reduce token usage (most recent tool calls are most relevant)
            MAX_TOOL_LOOP_MESSAGES = 20
            recent_messages = messages[-MAX_TOOL_LOOP_MESSAGES:] if len(messages) > MAX_TOOL_LOOP_MESSAGES else messages
            for msg in reversed(recent_messages):
                if isinstance(msg, ToolMessage):
                    prompt_parts.extend(_convert_last_message_to_prompt_parts(msg))
                elif isinstance(msg, AIMessage):
                    break
            prompt_parts.reverse()
        elif state.get("status") in ("BUILD_FAILED", "TEST_FAILED") and state.get("plausibility_log"):
            # Build/test failed in Plausibility; always enter explicit ERROR REPAIR mode,
            # regardless of existing conversation history.
            optimization_round = state.get('optimization_round', 1)
            plaus_log = state.get("plausibility_log", "")
            logger.info("--- DiagnosisAgent building ERROR REPAIR prompt (from build/test failure log) ---")
            base_prompt = DIAGNOSIS_ERROR_REPAIR_PROMPT.format(error_log=plaus_log)
            new_message_for_history = HumanMessage(content=base_prompt)
            prompt_parts = [{'text': base_prompt}]
        elif not messages or state.get("status") == "SETUP_COMPLETE":
            # First turn for this task (no messages) OR
            # first turn of a new optimization round (status reset to SETUP_COMPLETE in reflection_node).
            # Decide whether this is the initial diagnosis or a later round with reflection.
            optimization_round = state.get('optimization_round', 1)
            normalized_score = state.get('normalized_performance_score')
            # Get runtime_profile from task (not from state)
            # runtime_profile = task.get('runtime_profile') or 'No profiler data available.'
            
            if optimization_round >= 2:
                # Second (or later) diagnosis round: include reflection lessons and profiler data
                logger.info("--- DiagnosisAgent building SECOND ROUND prompt (with reflection + profiler data) ---")
                # Default empty lessons
                impl_lessons_str = ""
                perf_lessons_str = ""

                # Try to parse reflection_report if available
                reflection_report = state.get("reflection_report")
                if reflection_report:
                    try:
                        refl_data = json.loads(reflection_report)
                        if isinstance(refl_data, dict):
                            impl_lessons = refl_data.get("implementation_lessons") or []
                            perf_lessons = refl_data.get("performance_lessons") or []

                            if isinstance(impl_lessons, list):
                                impl_lessons_str = "\n".join(
                                    f"- {item}" for item in impl_lessons if isinstance(item, str) and item.strip()
                                )
                            if isinstance(perf_lessons, list):
                                perf_lessons_str = "\n".join(
                                    f"- {item}" for item in perf_lessons if isinstance(item, str) and item.strip()
                                )
                    except Exception:
                        logger.warning("Failed to parse reflection_report JSON; using default reflection fields.")

                speedup_str = (
                    f"{normalized_score:.4f}x"
                    if isinstance(normalized_score, (int, float)) and normalized_score is not None
                    else "unknown"
                )
                
                # base_prompt = DIAGNOSIS_REPAIR_PROMPT.format(
                #     reflection_lesson=f"Implementation lessons:\n{impl_lessons_str or '- (none)'}\n\nPerformance lessons:\n{perf_lessons_str or '- (none)'}",
                #     performance_speedup=speedup_str,
                #     runtime_profile=runtime_profile,
                # )
                base_prompt = DIAGNOSIS_REPAIR_PROMPT_NO_PROFILER.format(
                    reflection_lesson=f"Implementation lessons:\n{impl_lessons_str or '- (none)'}\n\nPerformance lessons:\n{perf_lessons_str or '- (none)'}",
                    performance_speedup=speedup_str,
                )
            else:
                # First turn: build initial prompt (without runtime_profile)
                initial_files = task.get('initial_files', [])
                relevant_memories = task.get('relevant_memories', '')
                logger.info("--- DiagnosisAgent building INITIAL prompt ---")
                base_prompt = DIAGNOSIS_INITIAL_PROMPT.format(
                    initial_file_paths="\n".join([f"- {fp}" for fp in initial_files]) if isinstance(initial_files, list) else initial_files,
                    relavent_experience=relevant_memories
                )
            new_message_for_history = HumanMessage(content=base_prompt)
            prompt_parts = [{'text': base_prompt}]
        else:
            # Continue conversation with last message
            prompt_parts = [{'text': last_msg.content if last_msg else ''}]

        # --- Call LLM (tools bound via BaseAgent) ---
        response = self._call_llm_conversational(
            prompt_parts,
            is_json=False
        )
        
        if not response or self.terminated_abnormally:
            return {"messages": [AIMessage(content="Error: LLM terminated early or returned no content.")], "status": "FAILED_AGENT_FINISH"}

        # --- Process Response (Parallel Tool Call Support) ---
        
        # This will be our return value
        return_payload = {}
        ai_response_message = None

        # Scan for tool calls and text
        # Response from _call_llm_conversational is a SimpleNamespace
        tool_calls = getattr(response, 'tool_calls', []) or []
        text_part = getattr(response, 'content', '') or ''

        # Ensure text_part is a string (handle list / non-str cases)
        if isinstance(text_part, list):
            text_part = " ".join(str(item) for item in text_part if item)
        elif not isinstance(text_part, str):
            text_part = str(text_part) if text_part else ''

        # Normalize tool_calls into a simple list of {name, args, id}
        formatted_tool_calls = []
        if tool_calls:
            for tc in tool_calls:
                if isinstance(tc, dict):
                    formatted_tool_calls.append({
                        'name': tc.get('name', ''),
                        'args': tc.get('args', {}),
                        'id': tc.get('id', f"call_{len(formatted_tool_calls)}")
                    })

        if formatted_tool_calls:
            remaining = max(0, self.max_tool_calls - self.tool_calls_made)
            selected_calls = formatted_tool_calls[:remaining] if remaining > 0 else []
            logger.info(f"--- DiagnosisAgent requesting {len(selected_calls)} tools ---")
            if selected_calls:
                ai_response_message = AIMessage(content=text_part.strip() if text_part else "", tool_calls=selected_calls)
                self.tool_calls_made += len(selected_calls)
            else:
                ai_response_message = AIMessage(content=text_part.strip() if text_part else "")
            
        else:
            # --- CASE 2: Agent provides a final response (no more tool calls) ---
            logger.info("--- DiagnosisAgent providing final diagnosis summary (no further tool calls) ---")
            final_text = text_part.strip() if text_part else ""
            if not final_text:
                final_text = "Diagnosis and implementation complete. No further issues to report."

            # Treat this as the final human-readable diagnosis/implementation report,
            # similar to the old DeveloperAgent behavior.
            return_payload["status"] = "DIAGNOSIS_COMPLETE"
            return_payload["diagnosis_report"] = final_text
            logger.info("=== Diagnosis Summary ===")
            logger.info(final_text)

            ai_response_message = AIMessage(content=final_text)

        # --- Construct Return ---
        return_messages = []
        if new_message_for_history:
            return_messages.append(new_message_for_history)
        return_messages.append(ai_response_message) # 2. Add AI's response
            
        return_payload["messages"] = return_messages
        
        return return_payload
