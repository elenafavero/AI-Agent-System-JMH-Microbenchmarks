import json
import re
from tools.agentic_search.BaseAgent import BaseAgent
from tools.agentic_search.prompts import REFLECTION_PROMPT
from langchain_core.messages import AIMessage
from tools.agentic_search.schemas import ReflectionResponse
from tools.agentic_search.log_utils import get_logger

def _serialize_workflow_state(state):
    """
    Creates a JSON-serializable copy of the workflow state, converting
    complex message objects into a readable string format.
    
    Optimized to reduce token usage by:
    - Only keeping the most recent messages (last 30 messages)
    - Truncating long tool responses
    - Summarizing early messages if needed
    """
    serializable_state = state.copy()

    # Limit messages to reduce token usage - only keep the most recent ones
    MAX_MESSAGES_FOR_REFLECTION = 30
    MAX_TOOL_RESPONSE_LENGTH = 2000  # Truncate long tool responses
    
    all_messages = serializable_state.get('messages', [])
    
    # Keep only the most recent messages
    if len(all_messages) > MAX_MESSAGES_FOR_REFLECTION:
        # Keep first 2 (initial prompt) + last N messages
        kept_messages = all_messages[:2] + all_messages[-MAX_MESSAGES_FOR_REFLECTION+2:]
    else:
        kept_messages = all_messages

    # Convert the messages list into a simple string representation
    message_log = []
    for msg in kept_messages:
        if msg.type == 'human':
            content = msg.content
            # Truncate very long human messages
            if len(content) > 3000:
                content = content[:3000] + "\n... [truncated]"
            message_log.append(f"USER:\n{content}\n")
        elif isinstance(msg, AIMessage) and msg.tool_calls:
            tool_calls = [f"  - {tc['name']}({json.dumps(tc['args'])[:500]})" for tc in msg.tool_calls]  # Truncate args
            message_log.append(f"AI requested tools:\n" + "\n".join(tool_calls) + "\n")
        elif msg.type == 'tool':
            tool_content = msg.content
            # Truncate long tool responses
            if len(tool_content) > MAX_TOOL_RESPONSE_LENGTH:
                tool_content = tool_content[:MAX_TOOL_RESPONSE_LENGTH] + "\n... [truncated]"
            message_log.append(f"TOOL RESPONSE for '{msg.tool_call_id}':\n{tool_content}\n")
        else: # Regular AI message
            content = msg.content
            # Truncate very long AI messages
            if len(content) > 3000:
                content = content[:3000] + "\n... [truncated]"
            message_log.append(f"AI:\n{content}\n")
    
    # Add summary if messages were truncated
    if len(all_messages) > MAX_MESSAGES_FOR_REFLECTION:
        message_log.insert(2, f"[NOTE: {len(all_messages) - MAX_MESSAGES_FOR_REFLECTION} earlier messages were omitted to save tokens]\n")
            
    serializable_state['messages'] = "\n".join(message_log)
    
    # Truncate plausibility_log if it's too long
    if 'plausibility_log' in serializable_state and isinstance(serializable_state['plausibility_log'], str):
        log = serializable_state['plausibility_log']
        MAX_LOG_LENGTH = 5000
        if len(log) > MAX_LOG_LENGTH:
            # Keep last N characters (most recent errors are usually more relevant)
            serializable_state['plausibility_log'] = "... [truncated, showing last " + str(MAX_LOG_LENGTH) + " chars]\n" + log[-MAX_LOG_LENGTH:]
    
    return json.dumps(serializable_state, indent=2)


class ReflectionAgent(BaseAgent):
    """
    An agent that reflects on a completed workflow and distills the key learnings
    into a structured "Experience Summary" for long-term memory.
    """
    def __init__(self, **kwargs):
        # Use structured output for JSON responses
        super().__init__(response_format=ReflectionResponse, **kwargs)
        self.logger = get_logger()

    def execute(self, final_state):
        """
        Takes the final state of a workflow and generates a structured summary.
        
        Args:
            final_state (dict): The complete AgentState from the LangGraph execution.

        Returns:
            dict or None: A dictionary representing the structured experience summary, or None on failure.
        """
        # Create a JSON-serializable string representation of the final state.
        workflow_summary_str = _serialize_workflow_state(final_state)

        prompt = REFLECTION_PROMPT.format(workflow_summary=workflow_summary_str)

        response_str = self._call_llm_conversational(
            prompt_parts=[{'text': prompt}], 
            is_json=True
        )

        if not response_str:
            return None

        # Check for structured response first (from structured output)
        structured_response = getattr(response_str, 'structured_response', None)
        if structured_response:
            # Convert Pydantic model to dict
            if hasattr(structured_response, 'model_dump'):
                # Pydantic v2
                parsed_json = structured_response.model_dump()
            elif hasattr(structured_response, 'dict'):
                # Pydantic v1
                parsed_json = structured_response.dict()
            else:
                # Already a dict
                parsed_json = structured_response
            
            self.logger.info("✓ Using structured response from ReflectionAgent")
            return parsed_json
        
        # Fallback to text parsing if structured output not available
        # Extract content from response (create_agent returns content directly)
        content = None
        if hasattr(response_str, 'content'):
            content = response_str.content
        elif hasattr(response_str, 'text'):
            content = response_str.text
        else:
            content = str(response_str)

        if not content:
            return None

        try:
            # Try to extract JSON from markdown code block
            match = re.search(r'```json(.*)```', content, re.DOTALL)
            if match:
                json_content = match.group(1).strip()
            else:
                # Try to find JSON object directly
                json_start = content.find('{')
                if json_start != -1:
                    json_content = content[json_start:]
                else:
                    raise json.JSONDecodeError("Cannot find start of JSON object.", content, 0)
            parsed_json = json.loads(json_content)
            return parsed_json
        except json.JSONDecodeError as e:
            logger = getattr(self, "logger", None) or get_logger()
            logger.error(f"ERROR: Failed to parse JSON response from ReflectionAgent. Error: {e}")
            logger.error(f"Raw response was: {content}")
            return None
