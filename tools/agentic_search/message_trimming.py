"""
Message trimming middleware for agents.
Automatically trims conversation history to prevent exceeding context window limits.
"""
from typing import Any, Optional
from langchain.agents import AgentState
from langchain.agents.middleware import before_model
from langchain_core.messages import BaseMessage, HumanMessage, AIMessage, ToolMessage, RemoveMessage
from langgraph.graph.message import REMOVE_ALL_MESSAGES
from langgraph.runtime import Runtime
from tools.agentic_search.log_utils import get_logger


# Configuration - Optimized for token efficiency
MAX_MESSAGES = 30  # Maximum number of messages to keep (reduced from 50)
KEEP_INITIAL_MESSAGES = 2  # Number of initial messages to always keep (system prompt + first user message)
KEEP_RECENT_MESSAGES = 8  # Number of recent messages to always keep (reduced from 10)


def trim_messages(
    state: AgentState, 
    runtime: Runtime,
    max_messages: int = MAX_MESSAGES,
    keep_initial: int = KEEP_INITIAL_MESSAGES,
    keep_recent: int = KEEP_RECENT_MESSAGES
) -> Optional[dict[str, Any]]:
    """
    Trim message history to prevent exceeding context window.
    
    Strategy:
    1. Always keep the first N messages (initial prompt)
    2. Always keep the last M messages (recent conversation)
    3. Remove messages in between if total exceeds max_messages
    
    Args:
        state: Agent state containing messages
        runtime: Runtime context
        max_messages: Maximum total messages to keep
        keep_initial: Number of initial messages to always keep
        keep_recent: Number of recent messages to always keep
    
    Returns:
        Update dict with trimmed messages, or None if no trimming needed
    """
    messages = state.get("messages", [])
    
    if not messages:
        return None
    
    total_messages = len(messages)
    
    # No trimming needed if within limit
    if total_messages <= max_messages:
        return None
    
    logger = get_logger()
    logger.info(f"--- Trimming messages: {total_messages} -> {max_messages} ---")
    
    # Strategy: Keep initial messages + recent messages, remove middle
    # Keep initial messages (system prompt, first user message, etc.)
    initial_messages = messages[:keep_initial]
    
    # Keep recent messages (last N messages including tool calls and responses)
    recent_messages = messages[-keep_recent:]
    
    # Check if there's overlap (shouldn't happen with reasonable config)
    if len(initial_messages) + len(recent_messages) >= total_messages:
        # If overlap or already within limit, no trimming needed
        return None
    
    # Combine: initial + recent (no middle section)
    new_messages = initial_messages + recent_messages
    
    # If we still have too many, trim more aggressively from recent messages
    if len(new_messages) > max_messages:
        # Keep all initial, reduce recent messages
        excess = len(new_messages) - max_messages
        recent_messages = recent_messages[excess:]
        new_messages = initial_messages + recent_messages
    
    logger.info(f"  Kept {len(initial_messages)} initial + {len(recent_messages)} recent = {len(new_messages)} total messages")
    
    # Return update to replace all messages
    return {
        "messages": [
            RemoveMessage(id=REMOVE_ALL_MESSAGES),
            *new_messages
        ]
    }


# Apply @before_model decorator to create the middleware
trim_messages_middleware = before_model(trim_messages)


def create_trimming_middleware(
    max_messages: int = MAX_MESSAGES,
    keep_initial: int = KEEP_INITIAL_MESSAGES,
    keep_recent: int = KEEP_RECENT_MESSAGES
):
    """
    Factory function to create a trimming middleware with custom parameters.
    
    Args:
        max_messages: Maximum total messages to keep
        keep_initial: Number of initial messages to always keep
        keep_recent: Number of recent messages to always keep
    
    Returns:
        A configured trimming middleware function
    """
    def custom_trim_messages(state: AgentState, runtime: Runtime) -> Optional[dict[str, Any]]:
        return trim_messages(state, runtime, max_messages, keep_initial, keep_recent)
    
    return before_model(custom_trim_messages)
