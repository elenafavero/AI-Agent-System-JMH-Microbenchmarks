from agents.planning import PlanningAgent
from agents.brainstorming import BrainstormingAgent
from agents.verifier import VerificationAgent
from agents.code import CodeAgent
from agents.config import ConfigAgent

from tools.extractorTool import extractorTool as extractor
from tools.similarityTool import sanity_check
from tools.writerTool import WriterTool

from tools.compilerTool import CompileTool 
from tools.runnerTool import RunnerTool

import os
import logging
import time

RXJAVA = 0
LOG4J = 0
KAFKA = 0
TDIGEST = 0
STREAMALG = 1


# RxJava PATHS
if RXJAVA:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/RxJava"
    PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks"
    ORIGINAL_BENCHMARK_DIR = os.path.join(PROJECT_DIR, "RxJava/src/jmh/java/io/reactivex/rxjava3")

# Log4J PATHS
if LOG4J:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/logging-log4j2-rel-2.25.4"
    PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks"
    ORIGINAL_BENCHMARK_DIR = os.path.join(PROJECT_DIR, "logging-log4j2-rel-2.25.4/log4j-perf-test/src/main/java/org/apache/logging/log4j/perf/jmh")

if KAFKA:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2"
    PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks"
    ORIGINAL_BENCHMARK_DIR = os.path.join(PROJECT_DIR, "kafka-4.0.2/jmh-benchmarks/src/main/java/org/apache/kafka/jmh")

if TDIGEST:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/t-digest-t-digest-3.2"
    PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks"
    ORIGINAL_BENCHMARK_DIR = os.path.join(PROJECT_DIR, "t-digest-t-digest-3.2/src/test")

if STREAMALG:
    SOURCE_PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks/streamalg"
    PROJECT_DIR  = "/Users/elena/Desktop/Thesis/MicroBenchmarks"
    GENERATED_BENCHMARK_DIR = os.path.join(PROJECT_DIR, "streamalg/src/main/java/benchmarks")


GENERATED_BENCHMAKRKS_DIR = os.path.join(PROJECT_DIR, "Generated_Benchmarks/src")

MAX_ATTEMPTS = 5
SANITY_CHECK = False
RANDOM_PLANNER = False

# Parent log, that contains all the other logs together
os.makedirs("logs", exist_ok=True)
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
    handlers=[
        logging.FileHandler("logs/system_full.log", mode="w"),
    ]
)

# log file for pipeline.py
logger = logging.getLogger("Pipeline")
_handler = logging.FileHandler("logs/pipeline.log", mode="w")
_handler.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
logger.addHandler(_handler)

if SANITY_CHECK:
    # hai cambiato GENERATED_BENCHMAKRKS_DIR -> vedi se funziona tutto ancora
    sanity_check(ORIGINAL_BENCHMARK_DIR, GENERATED_BENCHMAKRKS_DIR, PROJECT_DIR)
    exit(0)

execution_time_start = time.perf_counter()

token_input = 0
token_output = 0

# Agents
planner = PlanningAgent()
brainstormer = BrainstormingAgent(PROJECT_DIR)
verifier = VerificationAgent(PROJECT_DIR)


# Tools
writer = WriterTool(PROJECT_DIR, GENERATED_BENCHMAKRKS_DIR)
compiler = CompileTool(PROJECT_DIR)
runner = RunnerTool(PROJECT_DIR)

# 1. Extraction phase - extract all methods from the Java project
methods = extractor(SOURCE_PROJECT_DIR)
print(f"Extracted {len(methods)} methods from the project.")
logger.info(f"Extracted {len(methods)} methods from the project.")



# 2. PlanningAgent - selects the most important methods to benchmark
print("\033[1;32m\n=== Planning ===\033[0m")
logger.info("=== Planning Agent===")
selected_methods, token_input_temp, token_output_temp = planner.run(methods, SOURCE_PROJECT_DIR, RANDOM_PLANNER)
token_input += token_input_temp
token_output += token_output_temp
# selected_methods = [{'package': 'kafka.server', 'class_name': 'ReplicationQuotaManager', 'class_full_name': 'kafka.server.ReplicationQuotaManager', 'method': 'updateQuota', 'signature': 'ReplicationQuotaManager.updateQuota(Quota)', 'params': ['Quota'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/core/src/main/java/kafka/server/ReplicationQuotaManager.java', 'start_line': 66, 'end_line': 75}, {'package': 'kafka.server', 'class_name': 'ReplicationQuotaManager', 'class_full_name': 'kafka.server.ReplicationQuotaManager', 'method': 'isQuotaExceeded', 'signature': 'ReplicationQuotaManager.isQuotaExceeded(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/core/src/main/java/kafka/server/ReplicationQuotaManager.java', 'start_line': 83, 'end_line': 90}, {'package': 'kafka.server', 'class_name': 'ReplicationQuotaManager', 'class_full_name': 'kafka.server.ReplicationQuotaManager', 'method': 'isThrottled', 'signature': 'ReplicationQuotaManager.isThrottled(TopicPartition)', 'params': ['TopicPartition'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/core/src/main/java/kafka/server/ReplicationQuotaManager.java', 'start_line': 98, 'end_line': 100}, {'package': 'kafka.server', 'class_name': 'ReplicationQuotaManager', 'class_full_name': 'kafka.server.ReplicationQuotaManager', 'method': 'markThrottled', 'signature': 'ReplicationQuotaManager.markThrottled(String, List)', 'params': ['String', 'List'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/core/src/main/java/kafka/server/ReplicationQuotaManager.java', 'start_line': 116, 'end_line': 117}, {'package': 'org.apache.kafka.streams', 'class_name': 'KafkaStreams', 'class_full_name': 'org.apache.kafka.streams.KafkaStreams', 'method': 'createAndAddStreamThread', 'signature': 'KafkaStreams.createAndAddStreamThread(long, int)', 'params': ['long', 'int'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/streams/src/main/java/org/apache/kafka/streams/KafkaStreams.java', 'start_line': 1034, 'end_line': 1057}, {'package': 'org.apache.kafka.streams', 'class_name': 'KafkaStreams', 'class_full_name': 'org.apache.kafka.streams.KafkaStreams', 'method': 'waitOnState', 'signature': 'KafkaStreams.waitOnState(State, long)', 'params': ['State', 'long'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/streams/src/main/java/org/apache/kafka/streams/KafkaStreams.java', 'start_line': 295, 'end_line': 324}, {'package': 'org.apache.kafka.clients.producer', 'class_name': 'KafkaProducer', 'class_full_name': 'org.apache.kafka.clients.producer.KafkaProducer', 'method': 'send', 'signature': 'KafkaProducer.send(ProducerRecord)', 'params': ['ProducerRecord'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/clients/src/main/java/org/apache/kafka/clients/producer/KafkaProducer.java', 'start_line': 824, 'end_line': 825}, {'package': 'org.apache.kafka.clients.producer', 'class_name': 'KafkaProducer', 'class_full_name': 'org.apache.kafka.clients.producer.KafkaProducer', 'method': 'flush', 'signature': 'KafkaProducer.flush(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/clients/src/main/java/org/apache/kafka/clients/producer/KafkaProducer.java', 'start_line': 1193, 'end_line': 1208}, {'package': 'org.apache.kafka.streams', 'class_name': 'KafkaStreams', 'class_full_name': 'org.apache.kafka.streams.KafkaStreams', 'method': 'validateIsRunningOrRebalancing', 'signature': 'KafkaStreams.validateIsRunningOrRebalancing(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/streams/src/main/java/org/apache/kafka/streams/KafkaStreams.java', 'start_line': 394, 'end_line': 400}, {'package': 'kafka.server', 'class_name': 'ReplicationQuotaManager', 'class_full_name': 'kafka.server.ReplicationQuotaManager', 'method': 'removeThrottle', 'signature': 'ReplicationQuotaManager.removeThrottle(String)', 'params': ['String'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/core/src/main/java/kafka/server/ReplicationQuotaManager.java', 'start_line': 127, 'end_line': 128}, {'package': 'org.apache.kafka.clients.producer', 'class_name': 'KafkaProducer', 'class_full_name': 'org.apache.kafka.clients.producer.KafkaProducer', 'method': 'initTransactions', 'signature': 'KafkaProducer.initTransactions(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/clients/src/main/java/org/apache/kafka/clients/producer/KafkaProducer.java', 'start_line': 644, 'end_line': 652}, {'package': 'org.apache.kafka.clients.producer', 'class_name': 'KafkaProducer', 'class_full_name': 'org.apache.kafka.clients.producer.KafkaProducer', 'method': 'beginTransaction', 'signature': 'KafkaProducer.beginTransaction(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/clients/src/main/java/org/apache/kafka/clients/producer/KafkaProducer.java', 'start_line': 670, 'end_line': 675}, {'package': 'org.apache.kafka.clients.producer', 'class_name': 'KafkaProducer', 'class_full_name': 'org.apache.kafka.clients.producer.KafkaProducer', 'method': 'commitTransaction', 'signature': 'KafkaProducer.commitTransaction(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/clients/src/main/java/org/apache/kafka/clients/producer/KafkaProducer.java', 'start_line': 774, 'end_line': 781}, {'package': 'kafka.server', 'class_name': 'ReplicationQuotaManager', 'class_full_name': 'kafka.server.ReplicationQuotaManager', 'method': 'upperBound', 'signature': 'ReplicationQuotaManager.upperBound(NoArgs)', 'params': [], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/core/src/main/java/kafka/server/ReplicationQuotaManager.java', 'start_line': 131, 'end_line': 136}, {'package': 'org.apache.kafka.streams', 'class_name': 'KafkaStreams', 'class_full_name': 'org.apache.kafka.streams.KafkaStreams', 'method': 'setGlobalStateRestoreListener', 'signature': 'KafkaStreams.setGlobalStateRestoreListener(StateRestoreListener)', 'params': ['StateRestoreListener'], 'source_file': '/Users/elena/Desktop/Thesis/MicroBenchmarks/kafka-4.0.2/streams/src/main/java/org/apache/kafka/streams/KafkaStreams.java', 'start_line': 546, 'end_line': 552}]
print(f"Selected methods to generate benchmarks for: {len(selected_methods)}")
logger.info(f"Final selected methods to generate benchmarks for: {len(selected_methods)}")

# 3. Brainstorming and Compilation phase - for each selected method, generate a benchmark, try to compile and run it

generated_benchmarks = []

generation_time_start = time.perf_counter()
for n, method in enumerate(selected_methods, 1):
    print(f"\n\n\033[1;32mcn \033[0m")
    print(f"\n\n--> [{n}] Generating benchmark for {method['class_name']}.{method['method']}()\n")
    print(f"parameters: {method.get('params', 'No parameters')}\n")
    logger.info("=== Generation ===")
    logger.info(f"[{n}] Generating benchmark for {method['class_name']}.{method['method']}()")
    logger.info(f"parameters: {method.get('params', 'No parameters')}")
    

    error_output = None
    error_type = None
    benchmark_created = False
    benchmark_name = writer.create_name(method['class_name'], method['method'], method.get('params', []))
    benchmark_package = method['package']

    first_attempt = 1 # it is the first attempt of generation 

    # feedback loop
    for attempt in range(MAX_ATTEMPTS): 
        if attempt > 0:
            first_attempt = 0 # it is not the first attempt of generation anymore

        # 3a. Generation phase - generate benchmark code
        code, token_input_temp, token_output_temp = brainstormer.run(benchmark_name, method, benchmark_package, error_output, error_type, first_attempt)
        logger.info(f"Generated benchmark code (attempt {attempt+1})")
        token_input += token_input_temp
        token_output += token_output_temp

        # if code is empty, it means that the agent reached the recursion limit or an unexpected error happened, so we retry without writing the file and without trying to compile 
        if code == "":
            print("\033[1;31m[X]\033[0m", "Benchmark generation failed (empty code), retrying...")
            logger.info("Benchmark generation failed (empty code), retrying...")
            continue


        # write the generated benchmark to a file
        path = writer.write(benchmark_name, code, benchmark_package)

        base = os.path.dirname(PROJECT_DIR)  # /Users/elena/Desktop/Thesis
        relative_path = os.path.relpath(path, base)
        print("Benchmark written to:", relative_path)
        logger.info(f"Benchmark written to: {relative_path}")

        # 3b. Compilation check phase - try to compile the generated benchmark
        logger.info(f"=== Compilation check ===")
        compilation_result = compiler.run(benchmark_name, benchmark_package)
        compilation_success = compilation_result["success"]
        compilation_output = compilation_result["output"]

        if not compilation_success:
            print("\033[1;31m[X]\033[0m", "Compilation failed, retrying...")
            logger.info("Compilation failed, retrying...")
            error_type = "COMPILE"
            error_output = compilation_output   
            logger.info(f"Compilation error output:\n{compilation_output}")
            continue

        print("\033[1;32m[\u2713]\033[0m", "Compilation OK")
        logger.info("Compilation OK")
        error_output = None  
        error_type = None

        # 3c. Packaging phase
        logger.info(f"=== Packaging check ===")
        package_result = runner.package()
        package_success = package_result["success"]
        package_output = package_result.get("output", "Unknown packaging error")
        if not package_success:
            print("\033[1;31m[X]\033[0m", "Packaging failed, retrying...")
            logger.info("Packaging failed, retrying...")
            error_type = "PACKAGE"
            error_output = package_output
            logger.info(f"Packaging error output:\n{package_output}")
            continue
        
        print("\033[1;32m[\u2713]\033[0m", "Packaging OK")
        logger.info("Packaging OK")
        error_output = None  # reset error output if packaging is successful
        error_type = None

        # 3d. Running phase
        logger.info(f"=== Running check ===")
        run_result = runner.run_jar(benchmark_name)
        run_success = run_result["success"]
        run_output = run_result.get("output", "Unknown runtime error")
        if not run_success:
            print("\033[1;31m[X]\033[0m", "Benchmark execution failed, retrying...")
            logger.info("Benchmark execution failed, retrying...")
            error_type = "RUN"
            error_output = run_output
            logger.info(f"Runtime error output:\n{run_output}")
            continue
        
        print("\033[1;32m[\u2713]\033[0m", "Running OK")
        logger.info("Running OK")
        error_output = None  # reset error output if running is successful
        error_type = None


        # 4. VERIFICATION PHASE - verify the correctness of the generated benchmark
        print("\033[0;32m=== Verification ===\033[0m")
        logger.info("=== Verification ===")
        verification_result, verification_details, token_input_temp, token_output_temp = verifier.run(method, benchmark_name, code, benchmark_package)
        token_input += token_input_temp
        token_output += token_output_temp

        if not verification_result:
            print("\033[1;31m[X]\033[0m", "Benchmark is not meaningful, retrying...")
            logger.info("Benchmark is not meaningful, retrying...")
            error_type = "VERIFICATION"
            flaws_list = verification_details.get("critical_flaws", ["Unknown verification error"])
            suggestions = verification_details.get("suggestions", "No suggestions provided")
            error_output = f"QUALITY_ERROR: {'. '.join(flaws_list)}. Suggestions: {suggestions}"
            continue

        print("\033[1;32m[\u2713]\033[0m", "Verification OK")
        logger.info("Verification OK")
        error_output = None  # reset error output if running is successful
        error_type = None

        # TODO: do I need this?
        generated_benchmarks.append({
            "class_name": method['class_name'],
            "method_name": method['method'],
            "benchmark_name": benchmark_name,
            "benchmark_code": code,
            "first_attempt_success": first_attempt == 1
        })

        benchmark_created = True
    
        break

    if not benchmark_created:
        print(f"\033[1;31mFailed to generate compilable, runnable and meaningful benchmark after {MAX_ATTEMPTS} attempts\n\033[0m")
        logger.info(f"Failed to generate compilable, runnable and meaningful benchmark after {MAX_ATTEMPTS} attempts")
        # delete the generated file if it exists
        if os.path.exists(path):
            os.remove(path)
        continue

execution_time_end = time.perf_counter()
generation_time_end = time.perf_counter()


logger.info(f"=== Metrics ===")
# pass rate
total_benchmarks = len(selected_methods)
successful_benchmarks = len(generated_benchmarks)
pass_rate = (successful_benchmarks / total_benchmarks) * 100 if total_benchmarks > 0 else 0
logger.info(f"Total benchmarks attempted: {total_benchmarks}")
logger.info(f"Successfully generated benchmarks: {successful_benchmarks}")
logger.info(f"Pass rate: {pass_rate:.2f}%")

# pass rate without feedback loop (only first attempt)
first_attempt_successes = sum(1 for m in generated_benchmarks if m.get("first_attempt_success", False))
first_attempt_pass_rate = (first_attempt_successes / total_benchmarks) * 100
logger.info(f"Pass rate (first attempt only - without feedback loop): {first_attempt_pass_rate:.2f}%")

# average time to generate a benchmark - without planning phase
generation_time = generation_time_end - generation_time_start
average_time_per_benchmark = generation_time / total_benchmarks if total_benchmarks > 0 else 0
logger.info(f"Average time per benchmark (without planning phase): {average_time_per_benchmark:.2f} seconds")

# average time to generate a benchmark - with planning phase
total_execution_time = execution_time_end - execution_time_start
average_time_per_benchmark_with_planning = total_execution_time / total_benchmarks if total_benchmarks > 0 else 0
logger.info(f"Average time per benchmark (with planning phase): {average_time_per_benchmark_with_planning:.2f} seconds")
    
# price in $ for benchmark: Sum (Token In * price) + (Token Out * price)
# token_input_price = 0.00000015  # price per token input in $
# token_output_price = 0.00006 # price per token output in $ 
token_input_price = 0.0000025  # price per token input in $
token_output_price = 0.000015 # price per token output in $ 
total_cost = (token_input * token_input_price) + (token_output * token_output_price)
cost_per_benchmark = total_cost / total_benchmarks if total_benchmarks > 0 else 0
logger.info(f"Total tokens input: {token_input}")
logger.info(f"Total tokens output: {token_output}")
logger.info(f"Estimated total cost per benchmark: ${cost_per_benchmark:.4f}")





    
# 9. Sanity check
# sanity_check(ORIGINAL_BENCHMARK_DIR, GENERATED_BENCHMAKRKS_DIR, PROJECT_DIR)
 
    
        



