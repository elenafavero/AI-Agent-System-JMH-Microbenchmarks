import json
import re
from tools.agentic_search.BaseAgent import BaseAgent
from tools.agentic_search.prompts import DEVELOPER_INITIAL_PROMPT, DEVELOPER_REPAIR_PROMPT
from langchain_core.messages import AIMessage, ToolMessage, HumanMessage
from tools.agentic_search.log_utils import get_logger

MAX_TOOL_CALLS = 10
logger = get_logger()

class DeveloperAgent(BaseAgent):
    """
    A conversational DeveloperAgent that integrates into a LangGraph workflow.
    Supports tool calling to directly edit source code via edit tools.
    Uses LangChain's create_agent for automatic tool management.
    """
    def __init__(self, tools=None, **kwargs):
        # Tools should be passed from LangGraph.py to avoid circular import
        # If tools is None, agent will be created without tools (tools will be handled by ToolNode)
        super().__init__(tools=tools or [], **kwargs)
        self.max_tool_calls = MAX_TOOL_CALLS
        self.tool_calls_made = 0

    def reset(self):
        super().reset()
        self.tool_calls_made = 0

    def _convert_last_message_to_prompt_parts(self, last_message):
        if isinstance(last_message, ToolMessage):
            tool_content = last_message.content
            if isinstance(tool_content, str) and tool_content.strip().startswith("Error:"):
                err = (
                    f"Tool error ({last_message.tool_call_id}):\n{tool_content}\n"
                    "Please issue a corrected tool call or summarize changes if sufficient."
                )
                return [{'text': err}]
            return [{'text': f"Tool result ({last_message.tool_call_id}):\n{tool_content}"}]
        else:
            return [{'text': last_message.content}]

    def execute(self, state):
        """
        Executes one conversational turn for developer using tools.
        If tools are requested, returns an AIMessage with tool_calls.
        If no tools are requested, returns final AIMessage and advances attempt.
        """
        logger.info("\n--- Running Developer Node ---")
        messages = state.get('messages', [])
        task = state.get('task', {})
        initial_files = task.get('initial_files', [])
        
        new_message_for_history = None

        # Determine prompt parts (align with DiagnosisAgent pattern)
        last_msg = messages[-1] if messages else None
        if isinstance(last_msg, ToolMessage):
            # Internal tool-following loop
            prompt_parts = []
            # Limit to last 20 messages to reduce token usage (most recent tool calls are most relevant)
            MAX_TOOL_LOOP_MESSAGES = 20
            recent_messages = messages[-MAX_TOOL_LOOP_MESSAGES:] if len(messages) > MAX_TOOL_LOOP_MESSAGES else messages
            for msg in reversed(recent_messages):
                if isinstance(msg, ToolMessage):
                    prompt_parts.extend(self._convert_last_message_to_prompt_parts(msg))
                elif isinstance(msg, AIMessage):
                    break
            prompt_parts.reverse()
        elif len(self.messages) == 0:
            # Build INITIAL prompt (first turn)
            # Prefer structured diagnosis_report from AgentState; fall back to last_msg content if needed.
            diagnosis_text = state.get('diagnosis_report')
            if not diagnosis_text:
                diagnosis_text = last_msg.content if isinstance(last_msg, AIMessage) else (last_msg.content if last_msg else '')

            diagnosis_report = diagnosis_text or ""
            try:
                diag_data = json.loads(diagnosis_text) if diagnosis_text else None
                if isinstance(diag_data, dict) and isinstance(diag_data.get('issues'), list) and diag_data['issues']:
                    lines = []
                    for idx, issue in enumerate(diag_data['issues'], start=1):
                        lines.append(
                            f"Issue {idx}:\n"
                            f"Problem: {issue.get('problem', 'N/A')}\n"
                            f"Root Cause: {issue.get('root_cause', 'N/A')}\n"
                            f"Fix Strategy: {issue.get('fix_strategy', 'N/A')}\n"
                        )
                    diagnosis_report = "\n".join(lines)
                elif isinstance(diag_data, dict):
                    diagnosis_report = (
                        f"Problem: {diag_data.get('problem', 'N/A')}\n"
                        f"Root Cause: {diag_data.get('root_cause', 'N/A')}\n"
                        f"Fix Strategy: {diag_data.get('fix_strategy', 'N/A')}"
                    )
            except Exception:
                # If anything goes wrong, just keep the raw diagnosis_text
                pass
            prompt_text = DEVELOPER_INITIAL_PROMPT.format(
                    diagnosis_report=diagnosis_report,
                    target_file_paths="\n".join([f"- {fp}" for fp in initial_files])
            )
            new_message_for_history = HumanMessage(content=prompt_text)
            prompt_parts = [{'text': prompt_text}]
        else:
            # Subsequent conversational turn: repair if plausibility log available.
            repair_reason = state.get('plausibility_log')
            if repair_reason:
                last_changes = state.get('final_diff_content') or "N/A"
                try:
                    last_changes_str = str(last_changes)
                except Exception:
                    last_changes_str = "N/A"
                if len(last_changes_str) > 8000:
                    last_changes_str = last_changes_str[:8000]
                prompt_text = DEVELOPER_REPAIR_PROMPT.format(error_feedback=repair_reason, last_changes=last_changes_str)
                new_message_for_history = HumanMessage(content=prompt_text)
                prompt_parts = [{'text': prompt_text}]
            else:
                # Pass last AI text
                prompt_parts = [{'text': last_msg.content if last_msg else ''}]

        response = self._call_llm_conversational(
            prompt_parts,
            is_json=False
        )

        if not response or self.terminated_abnormally:
            return {"messages": [AIMessage(content="Error: LLM terminated early or returned no content.")], "status": "FAILED_AGENT_FINISH"}

        # Response from _call_llm_conversational is a SimpleNamespace
        tool_calls = getattr(response, 'tool_calls', []) or []
        text_part = getattr(response, 'content', '') or ''
        
        # Ensure text_part is a string (handle list case)
        if isinstance(text_part, list):
            text_part = " ".join(str(item) for item in text_part if item)
        elif not isinstance(text_part, str):
            text_part = str(text_part) if text_part else ''
        
        # Convert tool_calls format if needed
        formatted_tool_calls = []
        if tool_calls:
            for tc in tool_calls:
                if isinstance(tc, dict):
                    formatted_tool_calls.append({
                        'name': tc.get('name', ''),
                        'args': tc.get('args', {}),
                        'id': tc.get('id', f"call_{len(formatted_tool_calls)}")
                    })

        # Check if the last message is a ToolMessage with an error
        has_tool_error = False
        messages = state.get('messages', [])
        if messages:
            last_msg = messages[-1]
            if isinstance(last_msg, ToolMessage):
                tool_content = last_msg.content
                if isinstance(tool_content, str) and tool_content.strip().startswith("Error:"):
                    has_tool_error = True
                    logger.info(f"--- DeveloperAgent detected tool error, no retry counter ---")

        ai_response_message = None
        if formatted_tool_calls:
            remaining = max(0, self.max_tool_calls - self.tool_calls_made)
            selected_calls = formatted_tool_calls[:remaining] if remaining > 0 else []
            logger.info(f"--- DeveloperAgent requesting {len(selected_calls)} tools ---")
            if selected_calls:
                ai_response_message = AIMessage(content=text_part.strip() if text_part else "", tool_calls=selected_calls)
                self.tool_calls_made += len(selected_calls)
            else:
                ai_response_message = AIMessage(content=text_part.strip() if text_part else "")
        else:
            # No tools requested
            ai_response_message = AIMessage(content=text_part.strip() if text_part else "")

        messages_out = []
        if new_message_for_history:
            messages_out.append(new_message_for_history)
        messages_out.append(ai_response_message)
        ret = {"messages": messages_out}
        
        # Only mark as complete if:
        # 1. No tool calls were requested, AND
        # 2. There's no tool error (if there's an error, we want to retry)
        if not tool_calls and not has_tool_error:
            ret["status"] = "DEVELOPER_COMPLETE"
        # If there's a tool error but no new tool calls, don't set status.
        # should_continue_developer will detect the error and route to plausibility.
        
        return ret