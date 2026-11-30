# brainstorming.py
from llm import call_llm
import re
import os
from agents.code import CodeAgent
from agents.config import ConfigAgent
from agents.errorClassifier import identifyError

RXJAVA = 0
LOG4J = 0
KAFKA = 0
TDIGEST = 0
STREAMALG = 1

PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/"

# RxJava PATHS
if RXJAVA:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/RxJava"

# Log4J PATHS
elif LOG4J:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/logging-log4j2-rel-2.25.4"
    
elif KAFKA:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2"

elif TDIGEST:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/t-digest-t-digest-3.2"

elif STREAMALG:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/streamalg"

code_agent = CodeAgent(PROJECT_DIR, SOURCE_PROJECT_DIR)
config_agent = ConfigAgent(PROJECT_DIR)



class BrainstormingAgent:
    def __init__(self, project_src_path: str):
        self.project_src_path = project_src_path

    def run(self, benchmark_name: str, method_info: dict, full_package: str, error_output: str = None, error_type: str = None, first: int = 0):
        error_type, token_in_error, token_out_error = identifyError(error_output, error_type, first)
        match error_type:
            case "CODE_ERROR":
                benchmark_full_code, token_input, token_output = code_agent.run(method_info, benchmark_name, full_package, error_output)
            case "CONFIG_ERROR":
                benchmark_full_code, token_input, token_output = config_agent.run(method_info, benchmark_name, full_package, None, error_output)
            case _: # UNKNOWN_ERROR or no error or Code generation reached recurion limit
                benchmark_body, token_input_code, token_output_code = code_agent.run(method_info, benchmark_name, full_package, error_output)
                if benchmark_body != "":
                    benchmark_full_code, token_input_config, token_output_config = config_agent.run(method_info, benchmark_name, full_package, benchmark_body, error_output)
                else:
                    return benchmark_body, token_input_code, token_output_code
                token_input = token_input_code + token_input_config
                token_output = token_output_code + token_output_config

        return benchmark_full_code, token_input + token_in_error, token_output + token_out_error