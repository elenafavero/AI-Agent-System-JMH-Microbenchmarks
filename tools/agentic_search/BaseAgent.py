import os
from typing import List, Optional
from langchain.agents import create_agent
from langchain_google_genai import ChatGoogleGenerativeAI
from langchain_core.messages import BaseMessage, HumanMessage, AIMessage
from langchain_core.tools import BaseTool
from tools.agentic_search.log_utils import get_logger

# --- Configuration ---
API_KEY = os.environ.get("OPENAI_API_KEY")
logger = get_logger()
if not API_KEY:
    logger.warning("OPENAI_API_KEY environment variable not set.")

class BaseAgent:
    """
    Refactored base class for agents using LangChain's create_agent.
    Uses create_agent for automatic tool calling and message management.
    """
    def __init__(
        self, 
        model_name: str = "gpt-4o-mini",
        temperature: float = 0.3,
        max_output_tokens: int = 65536,
        tools: Optional[List[BaseTool]] = None,
        response_format=None
    ):
        """
        Initialize agent using LangChain's create_agent.
        
        Args:
            model_name: Model name (will strip 'google:' prefix if present)
            temperature: Temperature for generation
            max_output_tokens: Maximum output tokens
            tools: List of LangChain tools (passed to create_agent)
        """
        # Remove 'google:' prefix if present for ChatGoogleGenerativeAI
        clean_model_name = model_name.replace("google:", "").replace("google_genai:", "")
        
        # Create model
        model_kwargs = {
            "model": clean_model_name,
            "temperature": temperature,
            "max_output_tokens": max_output_tokens,
        }
        # Only add API key if provided
        if API_KEY:
            model_kwargs["google_api_key"] = API_KEY
        
        model = ChatGoogleGenerativeAI(**model_kwargs)
        
        # Create agent using create_agent (tools can be None for agents without tools)
        agent_kwargs = {
            "model": model,
            "tools": tools or []  # Empty list if no tools provided
        }
        
        # Add message trimming middleware to prevent context window overflow
        from tools.agentic_search.message_trimming import trim_messages_middleware
        agent_kwargs["middleware"] = [trim_messages_middleware]
        
        self.agent = create_agent(**agent_kwargs)
        
        self.tools = tools
        self.model_name = model_name
        self.temperature = temperature
        self.max_tokens = max_output_tokens
        self.response_format = response_format
        
        # Conversation history (messages list)
        self.messages: List[BaseMessage] = []
        self.terminated_abnormally = False

    def reset(self):
        """Resets the conversation history."""
        logger.info(f"--- Resetting conversation for {self.__class__.__name__} ---")
        self.messages = []
        self.terminated_abnormally = False

    def execute(self, *args, **kwargs):
        """Subclasses must implement this method."""
        raise NotImplementedError

    def _call_llm_conversational(
        self, 
        prompt_parts: List[dict], 
        is_json: bool = False
    ):
        """
        Manages a stateful conversation using LangChain's create_agent.
        
        Args:
            prompt_parts: List of dicts with 'text' key (for backward compatibility)
            is_json: Whether to request JSON response (handled in prompts)
            
        Returns:
            SimpleNamespace with 'content' and 'tool_calls' attributes
        """
        from types import SimpleNamespace
        
        logger.info(f"--- Calling {self.__class__.__name__} (using create_agent) ---")
        
        try:
            # Convert prompt_parts to HumanMessage
            text_content = ""
            for part in prompt_parts:
                if isinstance(part, dict) and 'text' in part:
                    text_content += part['text']
                elif isinstance(part, str):
                    text_content += part
            
            if not text_content:
                logger.warning("Empty prompt content")
                return None
            
            # Add user message to history
            user_message = HumanMessage(content=text_content)
            self.messages.append(user_message)
            
            logger.info(f"Sending message: {text_content[:300]}...")
            
            # Call agent with current state (messages)
            # create_agent returns a graph that expects {"messages": [...]}
            state = {"messages": self.messages}
            result = self.agent.invoke(state)
            
            if not result or 'messages' not in result:
                logger.warning("Empty response from agent")
                self.terminated_abnormally = True
                return None

            # Get the last message (should be AIMessage)
            new_messages = result['messages']
            if not new_messages:
                logger.warning("No new messages from agent")
                self.terminated_abnormally = True
                return None

            # Check for structured_response (from structured output)
            structured_response = result.get('structured_response')
            if structured_response:
                logger.info(f"✓ Received structured response: {type(structured_response).__name__}")
            
            # Find the new AI message (the one not in self.messages)
            response = None
            for msg in new_messages:
                if msg not in self.messages and isinstance(msg, AIMessage):
                    response = msg
                    break
            
            if not response:
                # Fallback: use the last message
                response = new_messages[-1]
            
            # Update message history
            self.messages = new_messages
            
            # Extract content and tool calls
            raw_content = response.content if hasattr(response, 'content') else str(response)
            
            # Handle content that might be a list (multiple content blocks)
            if isinstance(raw_content, list):
                # Join list items into a single string
                content = " ".join(str(item) for item in raw_content if item)
            elif isinstance(raw_content, str):
                content = raw_content
            else:
                content = str(raw_content)
            
            tool_calls = []
            
            # Check for tool calls in response
            # Filter out structured output tool calls - they're handled via structured_response
            structured_output_tool_names = ['DiagnosisReport', 'TestFinderResponse', 'ReflectionResponse']
            if hasattr(response, 'tool_calls') and response.tool_calls:
                for tc in response.tool_calls:
                    # Handle both dict and object formats
                    if isinstance(tc, dict):
                        tool_name = tc.get('name', '')
                        # Skip structured output tools
                        if tool_name not in structured_output_tool_names:
                            tool_calls.append({
                                'name': tool_name,
                                'args': tc.get('args', {}),
                                'id': tc.get('id', '')
                            })
                        elif not structured_response:
                            # If we see a structured output tool call but no structured_response,
                            # try to extract data from tool call args as fallback
                            tool_args = tc.get('args', {})
                            if tool_args:
                                logger.info(f"✓ Extracting structured data from tool call args for {tool_name}")
                                structured_response = tool_args
                    else:
                        tool_name = getattr(tc, 'name', '')
                        # Skip structured output tools
                        if tool_name not in structured_output_tool_names:
                            tool_calls.append({
                                'name': tool_name,
                                'args': getattr(tc, 'args', {}),
                                'id': getattr(tc, 'id', '')
                            })
                        elif not structured_response:
                            # Extract from tool call args as fallback
                            tool_args = getattr(tc, 'args', {})
                            if tool_args:
                                logger.info(f"✓ Extracting structured data from tool call args for {tool_name}")
                                structured_response = tool_args
            
            logger.info(f"LLM Tool Calls: {tool_calls}")
            if content:
                preview = content[:2000] if isinstance(content, str) else str(content)[:2000]
                logger.info(f"LLM Content: {preview}")
            
            # Include structured_response if available
            return SimpleNamespace(
                tool_calls=tool_calls, 
                content=content, 
                text=content,
                structured_response=structured_response if 'structured_response' in locals() else None
            )
            
        except Exception as e:
            logger.error(f"ERROR: API call failed for {self.__class__.__name__}. Reason: {e}", exc_info=True)
            self.terminated_abnormally = True
            return None