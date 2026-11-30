import json
import os
from llm import call_llm
import re
import logging
from langchain_core.messages import HumanMessage, AIMessage, ToolMessage
from tools.agentic_search.planning_graph import agent
from langgraph.errors import GraphRecursionError



RECURSION_LIMIT = 100

# log file for CodeAgent
logger = logging.getLogger("CodeAgent")
os.makedirs("logs", exist_ok=True)
_handler = logging.FileHandler("logs/code_agent.log", mode="w")
_handler.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
logger.addHandler(_handler)

class CodeAgent:
    def __init__(self, project_path: str, source_project_path: str):
        self.project_path = project_path
        self.source_project_path = source_project_path

        

    def run(self, method_info: dict, benchmark_name: str, full_package: str, error_output=None) -> tuple[str, int, int]:
        print(f"[CodeAgent] Generating benchmark code for {method_info['class_name']}.{method_info['method']}()\n")
        logger.info(f"Generating benchmark code for {method_info['class_name']}.{method_info['method']}()")

        total_in = 0
        total_out = 0

        class_name = method_info["class_name"]
        method_name = method_info["method"]
        source_file = method_info["source_file"]

        start = method_info["start_line"]
        end = method_info["end_line"]

        with open(source_file, "r", encoding="utf-8") as f:
            lines = f.readlines()

        imports = [l for l in lines if l.strip().startswith("import")]
        imports = imports[:5]
        method_code = "".join(lines[start-1:end])
        method_code = "".join(imports[:20]) + "\n" + method_code


        
        if error_output:
            package_path = full_package.replace('.', '/')
            path_old = os.path.join(
                self.project_path,
                "Generated_Benchmarks",
                "src", "main", "java", package_path,
                benchmark_name + ".java"
            )
            if os.path.exists(path_old):
                with open(path_old, "r") as file:
                    old_benchmark = file.read()

            if "QUALITY_ERROR" in error_output:
                print(f"[CodeAgent] Previous attempt was not a meaningful benchmark:")
                instruction = "The previous code compiled and run but was not valid. You must REWRITE the logic to ensure real work is performed and measured."
            else:
                print(f"[CodeAgent] Previous attempt had the following error during compilation or execution:\n{error_output}")
                instruction = "Fix the compilation/runtime error in the previous code."


            intro_section = f"""
                The previous version of the benchmark failed with this error:
                {error_output}

                Instruction: {instruction}

                Here is the code of the previous version of the benchmark to fix:
                {old_benchmark}

                Fix the code to resolve the error.
                - RETAIN all existing configuration annotations (@Fork, @Warmup, @Measurement, @BenchmarkMode, @OutputTimeUnit, @Threads).
                - RETAIN all existing imports for those annotations.
                - Focus ONLY on fixing the method body, @Setup, or missing functional imports.
            """
        else:
            
            intro_section = f"""
            Your task is to generate ONLY the structural benchmark code for this method: {class_name}.{method_name}()
            Write only the Java code of the benchmark class. Do not include any explanations or comments outside the code.

            CONSTRAINTS for initial generation:
            - DO NOT add execution configurations (@Fork, @Warmup, @Measurement, @BenchmarkMode, @OutputTimeUnit, @Threads).
            - Focus only on @Benchmark, @State, and @Setup.
            - Import only annotations required for the benchmark structure.
            """

        prompt = f"""
        You are a Java and JMH expert.

        {intro_section}

        Before generating any benchmark code, you MUST use the find_definition tool to locate the source of the method being tested. 
        Once located, use the read_file tool to inspect the exact imports and parameter types. Always use Fully Qualified Names 
        for any non-primitive type to avoid compilation ambiguities between project-specific classes and standard Java libraries.

        Follow these instructions:

        1. The benchmark class must be named: {benchmark_name}.

        2. The benchmark class MUST be placed in the EXACT same package as the original class: {full_package}.
           This is mandatory to access protected and package-private methods.

        3. Use proper JMH annotations:
            - @Benchmark
            - @State
            - @Setup when needed

        4. AVOID DEAD CODE ELIMINATION:
            - If the benchmarked method returns a value, always pass it to Blackhole.consume().
            - If the benchmarked method mutates an object (void return), consume a witness 
                that proves the mutation happened — for example, a size, position, checksum, 
                or the mutated object itself AFTER the call.
            - NEVER call Blackhole.consume() on @State fields before the benchmarked call. 
                Those objects already exist and cannot be eliminated by the JIT. 
                Consuming them adds noise without preventing anything.
            - Intermediate objects created INSIDE the benchmark method (local variables) 
                must be consumed if they are not passed to the method under test.
        

        5. REAL WORKLOAD: Never benchmark with empty inputs, zero-length collections, or null values unless the benchmark explicitly targets that edge case.
            Use @Param to vary input size across at least two meaningful values.
            Example:
                @Param({"10", "100", "1000"})
                int itemCount;

        6. DO NOT add try/catch blocks unless the benchmark is explicitly meant to measure exception-handling performance. 
            try/catch blocks hide real failures and prevent the benchmark from surfacing errors that indicate incorrect setup. Let exceptions propagate naturally.

        7. Exceptions MUST NOT be artificially swallowed or converted (for example returning Flowable.error(e) or returning the exception).
           Unexpected exceptions should naturally fail the benchmark execution.

        8. ALWAYS benchmark execution, not assembly. If the method returns a lazy type, subscription/execution is mandatory, not optional.

        9. Never use empty benchmark methods or methods that only create objects without consuming or executing them.

        10. The generated benchmark must be JIT-safe and JMH-correct.

        11. VISIBILITY RULE: You are now in the same package as the target class.
            You CAN and SHOULD access protected and package-private methods directly. 
            Do not use reflection.
        
        STRICT COMPILATION & VISIBILITY RULES (UNIVERSAL):
        12. EXTERNAL API ONLY: Use ONLY the public API of the library and standard Java libraries (java.*). 
            - NEVER import or use classes from packages containing '.internal.', '.impl.', '.testsupport.', or '.test.'.
            - These packages are often restricted or not available on the classpath, leading to compilation failures.

        13. ABSTRACTION OVER IMPLEMENTATION: Always prefer using Interfaces or Abstract Classes as types rather than concrete internal implementations.

        14. NO TEST DEPENDENCIES: Do not use any utility classes that are typically found in test-only scopes (e.g., AssertJ, Mockito, or library-specific TestHelpers) unless you are 100% sure they are in the main compile scope.

        15. TYPE MATCHING: When constructing arguments for the method under test:
            - Use public factory methods provided by the library.
            - Use standard Java types (Strings, Integers, Collections) whenever possible.
            - If a complex object is required, find a public way to instantiate it.

        16. AVOID REFLECTION: Do not use 'java.lang.reflect' to bypass visibility. If a method is not accessible via standard calls, it is not a good candidate for this benchmark.

        17. FULLY QUALIFIED NAMES: If you encounter any ambiguity between two classes with the same name, use the Fully Qualified Name (e.g., com.project.Type instead of just Type).

        18. LAZY / ASYNCHRONOUS EXECUTION RULES:
            - If the benchmarked method returns or creates a lazy, deferred, or asynchronous computation (such as streams,
            reactive types, futures, or pipelines), the benchmark MUST trigger execution AND wait for completion so that
            actual computation is performed.
            Examples:
            - Stream → use a terminal operation (count, collect, forEach)
            - Future / CompletionStage → join() or get()
            - Reactive Publisher → subscribe and consume emitted values
            - Iterable / Iterator → fully iterate through elements

        19. TYPE COMPATIBILITY RULES:
            - Generated benchmark inputs MUST match the parameter types of an existing method overload exactly.
            - Do NOT introduce type conversions, adapter methods, or helper methods unless they are explicitly defined in the target API.
            - Do not assume the existence of conversion methods based on naming patterns (e.g. toX(), asX(), fromX()).
            - If types do not match, select another valid overload or construct inputs of the required type directly.

        20. STRICT SYNTAX RULE FOR JMH: 
            - NEVER use Threads.MAX. If you want multiple threads, use @Threads(4) or @Threads(-1).
            - NEVER put quotes around Enum values in annotations.
                WRONG: @State("Scope.Benchmark")
                RIGHT: @State(Scope.Benchmark)
            Ensure import org.openjdk.jmh.annotations.*; is present.
            If a compilation error says "an enum annotation value must be an enum constant", it means you are using a String or an invalid constant in an annotation. Fix it by using a literal integer or a proper Enum reference.

        21. THREAD ANNOTATION: IF AND ONLY IF you determine the class is thread-safe and concurrent use is a primary performance concern
            (e.g. Processors, Subjects, thread-safe collections, concurrent queues),
            you MUST add a multi-thread benchmark variant using @Group and @GroupThreads
            to simulate real producer/consumer concurrency. Single-thread only is
            insufficient for concurrent data structures.
        
        22. AVOID CONSTANT FOLDING: Never use literal constants as benchmark inputs.
            All input values MUST be stored in non-final fields of a @State class.
            WRONG:
                processor.onNext(1);
            RIGHT:
                // in @State class
                int inputValue = 42;
                // in @Benchmark method
                processor.onNext(inputValue);
        
        23. If the method under test is extremely fast (e.g., simple flag setters or single additions), wrap the call in a loop inside 
        the @Benchmark method to process a batch of data (itemCount). This ammortizes JMH overhead.
                
        IMPORTANT: Return ONLY valid Java code. Do NOT include any Markdown, comments outside the code, headers, or backticks. The output must be directly compilable as a .java file.
        IMPORTANT: The first line of the file MUST be: package {full_package};

        Here is the source code of the method:
        {method_code}

        
        """

        code_inputs = {
            "messages": [HumanMessage(content=prompt)],
            "project_path": self.source_project_path,
        }

        code_result = ""

        try: 
            for output in agent.stream(code_inputs, config={"recursion_limit": RECURSION_LIMIT}):
                msg = code_inputs.get('messages', [])
                logger.info(f"prompt: {msg[-1].content if msg else 'N/A'}")
                logger.info(f"directory to explore: {code_inputs.get('project_path', 'No path provided')}")
                for node_name, state_update in output.items():
                    logger.info(f"[Node: {node_name}]")
                    logger.info(f"Agent state update: {state_update}")

                    if "messages" in state_update:
                        last_msg = state_update["messages"][-1]

                        if isinstance(last_msg, AIMessage):
                            # token usage
                            usage = last_msg.response_metadata.get("token_usage", {})
                            token_in = usage.get("prompt_tokens", 0)
                            token_out = usage.get("completion_tokens", 0)
                            logger.info(f"Tokens used - In: {token_in}, Out: {token_out}")
                            total_in += token_in
                            total_out += token_out

                            if last_msg.tool_calls:
                                for tc in last_msg.tool_calls:
                                    logger.info(f"- TOOL CALL: {tc['name']} Args: {tc['args']}")
                            else:
                                logger.info(f"[!!] AI RESPONSE: {last_msg.content}")
                                code_result = last_msg.content

                        elif isinstance(last_msg, ToolMessage):
                            content_preview = str(last_msg.content)[:200] + "..." if len(str(last_msg.content)) > 200 else last_msg.content
                            formatted_content = json.dumps(last_msg.content, indent=2)
                            logger.info(f"- TOOL RESULT: {last_msg.name} \n{formatted_content}")

            try:
                code_benchmark = clean_code(code_result)
                return code_benchmark, total_in, total_out
            except Exception as e:
                logger.error(f"Error in JSON parsing in CodeAgent: {e}")
                return "", total_in, total_out
            
        
        except GraphRecursionError as e:
            logger.warning(f"Recursion limit reached for {method_info['class_name']}.{method_info['method']}(): {e}")
            print(f"[CodeAgent] Recursion limit reached, skipping {method_info['class_name']}.{method_info['method']}()")
            return "", total_in, total_out
        except Exception as e:
            logger.error(f"Unexpected error in agent.stream for {method_info['class_name']}.{method_info['method']}(): {e}")
            print(f"[CodeAgent] Unexpected error, skipping: {e}")
            return "", total_in, total_out


        
def clean_code(code_result):
    # Rimuove i blocchi di codice markdown (```java, ```python, ```json, ```)
    code_result = re.sub(r"```[a-zA-Z]*", "", code_result)
    code_result = code_result.replace("```", "")
    
    lines = code_result.splitlines()
    clean_lines = []
    # Rimuove eventuali righe "spazzatura" prima del package
    started = False
    for line in lines:
        if line.strip().startswith("package") or line.strip().startswith("import"):
            started = True
        if started:
            clean_lines.append(line)
            
    return "\n".join(clean_lines).strip()
    