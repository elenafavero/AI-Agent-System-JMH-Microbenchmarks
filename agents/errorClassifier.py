from llm import call_llm
import logging
import os

# log file for ErrorClassifier
logger = logging.getLogger("ErrorClassifier")
os.makedirs("logs", exist_ok=True)
_handler = logging.FileHandler("logs/error_classifier.log", mode="w")
_handler.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
logger.addHandler(_handler)


def identifyError(error_output: str, error_type: str, first: int) -> tuple[str, int, int]:
    if error_type is None:
        if first != 1:
            logger.warning("Classified error as: UNKNOWN_ERROR")
        return "UNKNOWN_ERROR", 0, 0 # No error or Unknown error
    
    if error_type == "VERIFICATION":
        logger.info("Classified error as: CODE_ERROR")
        classification = "CODE_ERROR"
        return classification, 0, 0


    prompt = f"""
    You are a JMH benchmark error classifier for a multi-agent benchmark generation pipeline.

    Two agents exist:

    - CodeAgent → owns benchmark structure and core Java correctness
    - ConfigAgent → owns JMH execution configuration annotations

    Your task is to classify the error based on WHICH AGENT
    is responsible for fixing it.

    Return EXACTLY ONE of:

    CODE_ERROR
    CONFIG_ERROR
    UNKNOWN_ERROR

    Do NOT explain.
    Do NOT add punctuation.
    Do NOT use markdown.

    --------------------------------
    Classification rules
    --------------------------------

    CODE_ERROR:
    Errors related to benchmark structure or Java logic, including:

    - Missing or incorrect imports for: @Benchmark, @State, @Setup, Scope
    - Compilation errors related to the business logic of the benchmark.
    - Missing imports for functional Java classes (e.g., io.reactivex.*, java.util.*).
    - Errors involving @Benchmark, @State, @Setup.
    - If the error is in the core Java code (the "body" of the class).


    CONFIG_ERROR:
    Errors introduced by JMH configuration annotations, including:

    - Any error involving JMH-specific configuration, EVEN IF it is a Compilation Error.
    - Missing or incorrect imports for ANY JMH annotation EXCEPT @Benchmark, @State, @Setup.
    - Specific keywords: @Warmup, @Measurement, @Fork, @BenchmarkMode, @OutputTimeUnit, @Threads, @Param, and PROFILERS (e.g., GCProfiler, StackProfiler).
    - If the error is located in the annotation block ABOVE the class or involves JMH runner/profile packages.



    UNKNOWN_ERROR:
    - Maven/plugin failures
    - Dependency or environment issues
    - JVM/toolchain problems
    - Errors not clearly attributable to either agent

    --------------------------------

    Error output:

    {error_output}

    Return ONLY:
    CODE_ERROR
    or
    CONFIG_ERROR
    or
    UNKNOWN_ERROR
    """

    logger.info(f"LLM prompt:\n{prompt}")

    classification, token_in, token_out = call_llm(prompt)
    logger.info(f"Tokens used - In: {token_in}, Out: {token_out}")
    classification = classification.strip().upper()
    if classification not in ["CODE_ERROR", "CONFIG_ERROR", "UNKNOWN_ERROR"]:
        classification = "UNKNOWN_ERROR"
    print(f"[ErrorClassifier] Classified error as: {classification}")
    logger.info(f"Classified error as: {classification}")
    return classification, token_in, token_out
