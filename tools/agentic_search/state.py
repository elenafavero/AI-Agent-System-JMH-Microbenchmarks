from typing import TypedDict, List, Annotated
from langchain_core.messages import BaseMessage
from langgraph.graph.message import add_messages

# Graph state of the Planning Agent
class PlanningState(TypedDict):
    messages: Annotated[List[BaseMessage], add_messages]    # add_messages ensures that new messages are appended to the existing list rather than replacing it
    project_path: str
    selected_methods: List[dict] # Final list of selected methods with details 