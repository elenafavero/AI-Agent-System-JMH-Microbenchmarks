import json
import re
import logging
import os

from llm import call_llm

# log file for VerifierAgent
logger = logging.getLogger("VerifierAgent")
os.makedirs("logs", exist_ok=True)
_handler = logging.FileHandler("logs/verifier_agent.log", mode="w")
_handler.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
logger.addHandler(_handler)

class VerificationAgent:
    def __init__(self, project_src_path: str):
        self.project_src_path = project_src_path

    """
    check if the genrated benchmarks are meaningful
    """

    def run(self, method_info: dict, benchmark_name: str, benchmark_code: str, full_package: str):

        source_file = method_info["source_file"]

        start = method_info["start_line"]
        end = method_info["end_line"]

        with open(source_file, "r", encoding="utf-8") as f:
            lines = f.readlines()

        imports = [l for l in lines if l.strip().startswith("import")]
        imports = imports[:5]
        method_code = "".join(lines[start-1:end])
        method_code = "".join(imports[:20]) + "\n" + method_code

        prompt = f"""
            You are a Performance Engineering Expert specializing in JMH benchmarks.
            Your task is to assess if a JMH benchmark is scientifically meaningful.

            METHOD UNDER TEST: {method_info['method']} in class {method_info['class_name']}

            BENCHMARK CODE:
            {benchmark_code}

            EVALUATION CRITERIA:

            1. DEAD CODE ELIMINATION (DCE):
            - Every value computed inside the benchmark MUST be consumed via Blackhole
                or returned. This includes intermediate results inside loops, not only
                the final result.
            - Check: is blackhole.consume() called on every non-void result?

            2. CONSTANT FOLDING:
            - Benchmark inputs MUST come from non-final @State fields or @Param.
            - Literal constants (e.g. onNext(1), onNext(new Object())) inside the
                benchmark method are a flaw because the JVM may optimize them away.
            - Check: are all inputs read from mutable state fields?

            3. LOOP OPTIMIZATIONS:
            - Inside loops, never accumulate results in a local variable (sum += ...).
            - Use Blackhole inside the loop or return the accumulated result.

            4. SETUP OVERHEAD (INVO):
            - @Setup(Level.Invocation) should be avoided unless strictly necessary.
            - Heavy setup inside the @Benchmark method is generally a flaw. However, instantiating 
            the object under test within the benchmark method is acceptable and preferred when the 
            goal is to measure 'Fresh Object' performance without the overhead of Level.Invocation

            5. FORK CONFIGURATION:
            - @Fork(0) is always invalid.
            - @Fork(1) is the absolute minimum but insufficient for reliable results.
                Flag it as a warning but not a critical flaw.
            - Missing @Fork defaults to 5 which is acceptable.

            6. WARMUP AND MEASUREMENT:
            - Warmup iterations must be at least 3, time at least 1 second each.
            - Measurement iterations must be at least 5, time at least 1 second each.
            - Flag configurations below these thresholds as flaws.

            7. MEANINGFUL WORK — REAL EXECUTION:
            - The benchmark MUST trigger actual execution, not only object assembly.
            - For lazy or reactive types (RxJava, Streams, Futures): the benchmark
                MUST subscribe or block to force execution. A benchmark that only
                creates a pipeline without executing it is invalid.
            - For RxJava specifically: blockingSubscribe() or subscribe() with a
                consumer before onNext() calls is required to measure real emission.

            8. LAZY EXECUTION SEMANTICS:
            - For ReplaySubject/ReplayProcessor: if subscribe() is called AFTER
                onComplete(), the subscriber only receives replayed values from the
                buffer. This is a different behavior from live emission and must be
                flagged if the intent is to benchmark live emission.
            - Check the ORDER of subscribe() vs onNext() vs onComplete() calls.

            9. CONCURRENCY:
            - If the benchmarked class is designed for concurrent use (e.g. Subjects,
                Processors, thread-safe collections, concurrent queues), a single-thread
                benchmark (@Threads(1)) is insufficient.
            - Flag @Threads(1) as a warning when the target class is inherently
                concurrent. Suggest adding a @Group-based multi-thread variant.

            10. WORKLOAD SIZE:
                - A benchmark with a single item (one onNext, one element) does not
                represent realistic usage.
                - Inputs should be parameterized via @Param with at least two values
                covering different orders of magnitude.


            RESPONSE FORMAT:
            Return ONLY a valid JSON object with no markdown, no backticks, no explanation:
            {{
            "is_meaningful": <boolean>,
            "critical_flaws": ["list of critical issues, or empty list if none"],
            "warnings": ["list of non-critical issues worth noting, or empty list"],
            "suggestions": "concrete improvements or empty string if already good"
            }}
        """
       
        logger.info(f" Prompt:\n{prompt}")

        verification_result, tokens_in, tokens_out = call_llm(prompt)
        logger.info(f"Tokens used - In: {tokens_in}, Out: {tokens_out}")
        match = re.search(r'\{.*\}', verification_result, re.DOTALL)
        if match:
            clean_verification_result = match.group(0)
        else:
            clean_verification_result = verification_result

        try:
            dict_verification_result = json.loads(clean_verification_result)
        
        except json.JSONDecodeError:
            try:
                # Sostituiamo i newline reali con la stringa "\n" che il JSON accetta
                fixed_json = clean_verification_result.replace('\n', '\\n').replace('\r', '\\r')
                # Attenzione: così però rompiamo le graffe! Dobbiamo rimetterle a posto
                fixed_json = fixed_json.replace('\\n{', '{').replace('}\\n', '}')
                dict_verification_result = json.loads(fixed_json)
            except:
                print("[VerifierAgent] Error: LLM returned unparseable text.")
                logger.error(f"LLM returned unparseable text:\n{verification_result}")
                dict_verification_result = {
                    "is_meaningful": False,
                    "critical_flaws": ["Invalid JSON formatting"],
                    "suggestions": "The LLM response contained illegal characters."
                }

        logger.info(f"Verification details:")
        logger.info(f"- is_meaningful: {dict_verification_result.get('is_meaningful', False)}")
        logger.info(f"- Flaws: {dict_verification_result.get('critical_flaws', [])}")
        logger.info(f"- Suggestions:\n{dict_verification_result.get('suggestions', '')}")


        print(f"Verification details:")        
        print(f"- is_meaningful: {dict_verification_result.get('is_meaningful', False)}")
        print(f"- Flaws: {dict_verification_result.get('critical_flaws', [])}")
        print(f"- Suggestions:\n{dict_verification_result.get('suggestions', '')}")

        return dict_verification_result.get("is_meaningful", False), dict_verification_result, tokens_in, tokens_out