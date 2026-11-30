import os
from llm import call_llm
import logging


# log file for ConfigAgent
logger = logging.getLogger("ConfigAgent")
os.makedirs("logs", exist_ok=True)
_handler = logging.FileHandler("logs/config_agent.log", mode="w")
_handler.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
logger.addHandler(_handler)

class ConfigAgent:
    def __init__(self, project_src_path: str):
        self.project_src_path = project_src_path

    def run(self, method_info: dict, benchmark_name: str, full_package: str, partial_code: str, error_output=None):
        source_file = method_info["source_file"]
        method_name = method_info["method"]
        method_class = method_info["class_name"]
        print(f"[ConfigAgent] Generating benchmark configuration for {method_class}.{method_name}()\n")
        logger.info(f"Generating benchmark configuration for {method_class}.{method_name}() in {source_file}")

        start = method_info["start_line"]
        end = method_info["end_line"]

        with open(source_file, "r", encoding="utf-8") as f:
            lines = f.readlines()

        imports = [l for l in lines if l.strip().startswith("import")]
        imports = imports[:5]
        method_code = "".join(lines[start-1:end])
        method_code = "".join(imports[:20]) + "\n" + method_code
        
        feedback_section = ""
        if error_output:
            print(f"[ConfigAgent] Previous attempt had the following error during compilation or execution:\n{error_output}")
            logger.info(f"Previous attempt had the following error during compilation or execution:\n{error_output}")
            package_path = full_package.replace('.', '/')
            path_old = os.path.join(
                self.project_src_path,
                "Generated_Benchmarks",
                "src", "main", "java", package_path,
                benchmark_name + ".java"
            )
            if os.path.exists(path_old):
                with open(path_old, "r") as file:
                    old_benchmark = file.read()

            intro_section = f"""
                The previous version of the benchmark had the following error during compilation or execution:
                {error_output}
                Here is the code of the previous version of the benchmark:
                {old_benchmark}

                Fix the code to resolve the error.
                IMPORTANT: keep the code logic, class structure, and setup logic already present in the old benchmark, and focus on fixing the configuration annotations and parameters to resolve the error.
            """
        else: 
            intro_section = f"""
            Your task is to generate ONLY the execution configuration for this already existing JMH benchmark:
            {partial_code}
            """
        # TODO: da cambiare il vincolo sulle fork a 3
        prompt = f"""
            You are a Java and JMH expert.

            {intro_section}


            You are NOT allowed to modify:
            - the benchmark method logic
            - the class structure and name
            - the setup logic
            - the target method invocation

            You are responsible ONLY for adding these configuration annotations.
            Follow these STRICT rules for each:

            Follow these STRICT rules for each:
            FORK:
            - NEVER set @Fork(0) or @Fork(1).
            - Always use @Fork(3) as minimum. 
            - More forks = more reliable results across different JVM instances.

            WARMUP:
            - Always use at least @Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS).
            - Never use less than 3 warmup iterations.
            - Never use time < 1 second per iteration.

            MEASUREMENT:
            - Always use at least @Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS).
            - Never use less than 5 measurement iterations.
            - Never use time < 1 second per iteration.

            BENCHMARK MODE:
            - Use Mode.Throughput for methods that process data (default choice).
            - Use Mode.AverageTime only when latency of a single operation is the focus.
            - NEVER mix modes without a clear reason.

            OUTPUT TIME UNIT:
            - Use TimeUnit.SECONDS for Mode.Throughput.
            - Use TimeUnit.MICROSECONDS or TimeUnit.NANOSECONDS for Mode.AverageTime.

            THREADS:
            - Default to @Threads(1) for non-concurrent benchmarks.
            - If @Group is present in the benchmark, DO NOT add a global @Threads annotation
            — thread counts are already declared per group via @GroupThreads.
            - NEVER use Threads.MAX. Use @Threads(4) or omit entirely.

            IMPORTANT: The goal is scientific validity. Conservative, stable configurations
            are always preferred over aggressive ones. When in doubt, use more iterations
            and more forks, not fewer.

            When you introduce configuration annotations, you MUST also add the required imports.
            Do NOT modify existing imports unrelated to configuration.

            Do not include any explanations or comments outside the code.
            Return the full Java code of the benchmark class, with the necessary configuration annotations and parameter values to make it compile and run without errors. 
            Produce a configuration that yields scientifically valid and reproducible results.
            Compilation correctness is a necessary condition, not the goal.
        """
        logger.info(f"Prompt for LLM:\n{prompt}")
        generated_benchmark, tokens_in, tokens_out = call_llm(prompt)

        

        clean_benchmark = generated_benchmark.strip()
        clean_benchmark = clean_benchmark.replace("```java", "").replace("```", "").strip()
        logger.info(f"Generated benchmark code:\n{clean_benchmark}")
        logger.info(f"Tokens used - In: {tokens_in}, Out: {tokens_out}")

        return clean_benchmark, tokens_in, tokens_out