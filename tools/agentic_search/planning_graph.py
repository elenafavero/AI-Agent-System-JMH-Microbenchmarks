from langgraph.graph import StateGraph, END
from langgraph.prebuilt import ToolNode
from llm import model, tools 
from .state import PlanningState
from langchain_core.messages import ToolMessage

def agent_node(state: PlanningState):
    bound_model = model.bind_tools(tools)
    
    # Tronca i ToolMessage troppo lunghi nella history
    messages = []
    for msg in state["messages"]:
        if isinstance(msg, ToolMessage) and len(str(msg.content)) > 3000:
            truncated = str(msg.content)[:3000] + "\n...[truncated]"
            msg = ToolMessage(content=truncated, tool_call_id=msg.tool_call_id, name=msg.name)
        messages.append(msg)
    
    response = bound_model.invoke(messages)
    return {"messages": [response]}

def should_continue(state: PlanningState):
    last_message = state["messages"][-1]
    if last_message.tool_calls:
        return "tools"
    return END

# Graph construction
agent_builder = StateGraph(PlanningState)

agent_builder.add_node("agent", agent_node)     # when we end up in this node, the agent_node function will be executed
agent_builder.add_node("tools", ToolNode(tools))

agent_builder.set_entry_point("agent")

agent_builder.add_edge("tools", "agent")
agent_builder.add_conditional_edges("agent", should_continue)

agent = agent_builder.compile()
