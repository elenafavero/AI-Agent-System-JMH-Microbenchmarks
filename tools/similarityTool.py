import os
import re
import Levenshtein
from pathlib import Path


"""
It only extracts, for example:
    @Benchmark
    public String blockingGet_Empty() {
        return emptyMaybe.blockingGet(defaultValue);
    }
it does not extract the Setup method, the class declaration, the imports, etc. -> TODO
"""


def sanity_check(original_benchmark_dir, generated_benchmark_dir, project_dir):
    # 9. Sanity check
    print("\033[1;32m\n=== Sanity check ===\033[0m")
    original_units = extract_benchmark_units(original_benchmark_dir)
    print(f"Extracted {len(original_units)} original benchmark units.")

    generated_benchmarks = extract_benchmark_units(generated_benchmark_dir)
    print(f"Extracted {len(generated_benchmarks)} generated benchmark units.\n")


    sum = 0 
    too_similar = 0

    for i, gen in enumerate(generated_benchmarks, 1):
        file_name = os.path.basename(gen["source_file"])
        print(f"\n[{i}] Comparing benchmark {gen['benchmark_name']} from {file_name} with original benchmarks:")
        # print(gen["code"], "\n")
        gen_code = normalize_code(gen["code"], "name+return")  # None, "name", "name+return"
        # print("--> Normalized generated code:")
        # print(gen_code, "\n")

        min_distance = 1.0

        for ref in original_units:
            ref_code = normalize_code(ref["code"], "name+return")  # None, "name", "name+return"
            dist = normalized_edit_distance(gen_code, ref_code)
            if dist < min_distance:
                min_distance = dist
                most_similar_file = ref["source_file"]
                most_similar_benchmark = ref["benchmark_name"]
                most_similar_code = ref_code
                
        sum += min_distance
        print(f"- Min normalized edit distance: {min_distance:.4f}")
        print(f"- Most similar benchmark is: {most_similar_benchmark} from {Path(most_similar_file).relative_to(project_dir)}\n")
        # print(most_similar_code, "\n")  

        if min_distance < 0.05: # 0.2
            print("\033[1;33m[\u2713] [!] HIGH SIMILARITY - Possible reuse\n\033[0m")
            too_similar += 1
        elif min_distance < 0.1:
            print("\033[1;33m[\u2713] Suspicious similarity\n\033[0m")


    print(f"\n--> Average minimum normalized edit distance across generated benchmarks: {sum/len(generated_benchmarks):.4f}")
    print(f"Percentage of benchmarks with high similarity: {too_similar/len(generated_benchmarks)*100:.2f}%")

    return


def extract_benchmark_units(root_folder):
    benchmark_units = []

    for root, _, files in os.walk(root_folder):
        for file in files:
            if file.endswith(".java"):
                path = os.path.join(root, file)

                with open(path, "r", encoding="utf-8") as f:
                    content = f.read()

                # trova tutte le occorrenze di @Benchmark
                for match in re.finditer(r'@Benchmark\n', content):
                    start_index = match.start()

                    # trova la prima { dopo @Benchmark
                    brace_start = content.find('{', start_index)
                    if brace_start == -1:
                        continue

                    # ora facciamo brace matching
                    brace_count = 0
                    i = brace_start
                    while i < len(content):
                        if content[i] == '{':
                            brace_count += 1
                        elif content[i] == '}':
                            brace_count -= 1
                            if brace_count == 0:
                                # fine del metodo
                                method_code = content[start_index:i+1]
                                benchmark_units.append({
                                    "source_file": path,
                                    "code": method_code,
                                    "benchmark_name": get_benchmark_name({"code": method_code})
                                })
                                break
                        i += 1

    return benchmark_units


def get_benchmark_name(benchmark_unit):
    code = benchmark_unit["code"]
    match = re.search(r'public\s+[\w<>\.,\s?\[\]]+\s+(\w+)\s*\(', code)
    if match:
        return match.group(1)
    return None


def normalize_code(code, type):
    # rimuove commenti
    code = re.sub(r'//.*', '', code)
    code = re.sub(r'/\*.*?\*/', '', code, flags=re.DOTALL)
    # rimuove annotation
    code = re.sub(r'@\w+(\([^)]*\))?', '', code)
    # normalizza whitespace
    code = re.sub(r'\s+', ' ', code).strip()

    # a.
    if type == None:
        normalized_signature_code = code

    # b. substitute benchmark name and return type with placeholders
    elif type == "name+return":
        normalized_signature_code = re.sub(
            r'public\s+[\w<>\[\]]+\s+\w+\s*\(', 
            'public void placeholder(', 
            code
        )

    # c. substitute only benchmark name with placeholder, keep return type
    elif type == "name":
        normalized_signature_code = re.sub(
            r'public\s+([\w<>\[\]]+)\s+\w+\s*\(', 
            r'public \1 placeholder(', 
            code
        )


    return normalized_signature_code



def normalized_edit_distance(str1, str2):
    distance = Levenshtein.distance(str1, str2)
    # normalizza dividendo per lunghezza massima
    max_len = max(len(str1), len(str2))
    if max_len == 0:
        return 0
    return distance / max_len



