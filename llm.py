from dotenv import load_dotenv
import os
import time
import random
import re

load_dotenv(".env")

from langchain_openai import ChatOpenAI
from langchain_core.callbacks import BaseCallbackHandler
from tools.agentic_search.LangGraph import list_files, list_module_layout, read_file, find_file_by_name, list_java_symbols, find_usages, find_definition

tools = [read_file, list_files, list_module_layout, find_file_by_name, list_java_symbols, find_usages, find_definition]

OPENAI_API_KEY = os.getenv("OPENAI_API_KEY")

model = ChatOpenAI(
    #model="gpt-4o-mini",
    model="gpt-5.4",
    openai_api_key=OPENAI_API_KEY,
)

print(model.model_dump())  

def call_llm(prompt: str, max_retries=5) -> str:
    for attempt in range(max_retries):
        try:
            response = model.invoke(prompt)
            # token usage
            usage = response.response_metadata.get("token_usage", {})
            tokens_in = usage.get("prompt_tokens", 0)
            tokens_out = usage.get("completion_tokens", 0)
            return response.content, tokens_in, tokens_out
        
        except Exception as e:
            error_msg = str(e)
            if "429" in error_msg or "rate_limit" in error_msg.lower():
                retry_delay = extract_retry_delay(error_msg)
                sleep_time = retry_delay + random.uniform(0.5, 2)
                print(
                    f"\033[1;33m[QUOTA EXCEEDED]\033[0m "
                    f"Attempt {attempt+1}/{max_retries}. "
                    f"Sleeping {sleep_time:.2f}s..."
                )
                time.sleep(sleep_time)
            else:
                print(f"An unexpected error occurred: {e}")
                raise e       
    raise Exception("Max retries reached. Model is still unavailable.")



def extract_retry_delay(error_msg: str, default=30):
    match = re.search(r"Please try again in (\d+)s", error_msg)
    if match:
        return int(match.group(1))
    return default



class MyTokenHandler(BaseCallbackHandler):
    def __init__(self):
        self.last_metadata = {}

    def on_llm_end(self, response, **kwargs):
        if response.llm_output and "token_usage" in response.llm_output:
            self.last_metadata = response.llm_output["token_usage"]
        elif hasattr(response, 'usage_metadata'):
            self.last_metadata = response.usage_metadata