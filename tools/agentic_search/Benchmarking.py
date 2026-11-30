import os
import subprocess
import json
import re
import csv
from tools.agentic_search.log_utils import get_logger

logger = get_logger()


class Benchmarking:
    """
    A utility class responsible for running JMH benchmarks.
    Runs clean benchmarks (no profiler) to get performance scores.
    jmh_case and jmh_params are automatically loaded from Dataset/PerfOpt/<repo>/<task_id>.json by the script.
    """

    def _run_command(self, cmd, cwd=None):
        """Helper to run a shell command and capture its output."""
        logger.info(f"Executing command: {cmd}")
        try:
            # We use shell=True here because we are passing a full command string
            # constructed for the bash script.
            result = subprocess.run(
                cmd, 
                shell=True, 
                stdout=subprocess.PIPE, 
                stderr=subprocess.STDOUT, 
                text=True, 
                check=False, # We handle return code manually
                cwd=cwd
            )
            return result.returncode, result.stdout
        except Exception as e:
            return 1, str(e)

    def _clean_json_content(self, content):
        """
        Clean JSON content to fix common formatting issues:
        - Fix unescaped newlines in string values (e.g., "decimal(10,\n5)" -> "decimal(10,\\n5)")
        - Remove invalid control characters
        - Handle malformed JSON from JMH output
        """
        # Process character by character to handle multi-line strings correctly
        result = []
        i = 0
        in_string = False
        escape_next = False
        
        while i < len(content):
            char = content[i]
            
            if escape_next:
                # Previous char was backslash, this char is escaped
                result.append(char)
                escape_next = False
                i += 1
                continue
            
            if char == '\\':
                # Next char will be escaped
                result.append(char)
                escape_next = True
                i += 1
                continue
            
            if char == '"':
                # Toggle string state
                in_string = not in_string
                result.append(char)
                i += 1
                continue
            
            if in_string:
                # Inside a string value: escape unescaped newlines and control chars
                if char == '\n':
                    result.append('\\n')
                elif char == '\r':
                    result.append('\\r')
                elif char == '\t':
                    result.append('\\t')
                elif ord(char) < 32:
                    # Remove other control characters from strings
                    pass
                else:
                    result.append(char)
            else:
                # Outside string: preserve structure (newlines, tabs are part of JSON formatting)
                if ord(char) < 32 and char not in ['\n', '\r', '\t', ' ']:
                    # Remove invalid control characters outside strings
                    pass
                else:
                    result.append(char)
            
            i += 1
        
        return ''.join(result)

    def _normalize_params_strings_in_file(self, path):
        """
        Normalize whitespace (especially newlines) inside JMH params values
        and write the cleaned JSON back to disk. This ensures that fields
        like "type" do not contain embedded newlines, so bench/dev_bench
        JSONs stay consistent. This mirrors the logic in
        Scripts/generate_org_dev_scores_from_perfopt.py.
        """
        if not os.path.exists(path):
            return

        try:
            with open(path, "r", encoding="utf-8") as f:
                data = json.load(f)
        except Exception:
            # If parsing fails, let _parse_jmh_result + _clean_json_content handle it elsewhere.
            return

        changed = False

        def normalize_params_in_obj(obj):
            nonlocal changed
            if isinstance(obj, list):
                for entry in obj:
                    normalize_params_in_obj(entry)
            elif isinstance(obj, dict):
                # If this dict has a "params" field, normalize its string values.
                if "params" in obj and isinstance(obj["params"], dict):
                    params_dict = obj["params"]
                    for k, v in list(params_dict.items()):
                        if isinstance(v, str):
                            new_v = re.sub(r"\s+", " ", v.replace("\n", " ").replace("\r", " ")).strip()
                            if new_v != v:
                                params_dict[k] = new_v
                                changed = True

                # Also normalize any "jmh_params" dict (task metadata files)
                if "jmh_params" in obj and isinstance(obj["jmh_params"], dict):
                    jp = obj["jmh_params"]
                    for k, v in list(jp.items()):
                        if isinstance(v, str):
                            new_v = re.sub(r"\s+", " ", v.replace("\n", " ").replace("\r", " ")).strip()
                            if new_v != v:
                                jp[k] = new_v
                                changed = True

                # Recurse into possible nested containers
                for v in obj.values():
                    normalize_params_in_obj(v)

        normalize_params_in_obj(data)

        if changed:
            try:
                with open(path, "w", encoding="utf-8") as f:
                    json.dump(data, f, ensure_ascii=False, indent=2)
                logger.info(f"Normalized params strings in JSON file: {path}")
            except Exception as e:
                logger.warning(f"Warning: failed to write normalized JSON back to {path}: {e}")

    def _parse_jmh_result(self, json_path, expected_mode=None, expected_benchmark=None, expected_params=None):
        """
        Parses the JSON output from a JMH run to find the primary metric score.
        If expected values are provided, searches for a matching benchmark result.
        
        Args:
            json_path: Path to JMH result JSON file
            expected_mode: Optional expected mode (e.g., 'avgt', 'thrpt')
            expected_benchmark: Optional expected benchmark name
            expected_params: Optional expected params dict
        
        Returns: (dict with score, mode, benchmark, params) or (None, error)
        """
        try:
            # Read file content first
            with open(json_path, 'r', encoding='utf-8', errors='replace') as f:
                content = f.read()
            
            # Try to parse JSON directly first
            try:
                results = json.loads(content)
            except json.JSONDecodeError as e:
                # If parsing fails, try to clean the content
                logger.warning(f"Initial JSON parse failed: {e}. Attempting to clean JSON content...")
                cleaned_content = self._clean_json_content(content)
                try:
                    results = json.loads(cleaned_content)
                    logger.info("Successfully parsed JSON after cleaning.")
                except json.JSONDecodeError as e2:
                    # If cleaning doesn't help, try a more aggressive approach
                    logger.warning(f"Cleaned JSON parse also failed: {e2}. Trying more aggressive fix...")
                    # Try to fix common issues: unescaped newlines in string values
                    # This regex finds string values with unescaped newlines and escapes them
                    import re
                    # Pattern: "key" : "value\nmore" -> "key" : "value\\nmore"
                    fixed_content = re.sub(
                        r'("(?:[^"\\]|\\.)*")\s*:\s*"([^"]*)\n([^"]*)"',
                        r'\1: "\2\\n\3"',
                        cleaned_content,
                        flags=re.MULTILINE
                    )
                    try:
                        results = json.loads(fixed_content)
                        logger.info("Successfully parsed JSON after aggressive fix.")
                    except json.JSONDecodeError as e3:
                        return None, f"Error parsing JMH result file after multiple cleanup attempts: {e3}. Original error: {e}"
            if not results:
                return None, "JMH result file is empty."
            
            # After successful parsing, normalize params strings in the JSON file
            # (same logic as generate_org_dev_scores_from_perfopt.py)
            self._normalize_params_strings_in_file(json_path)
            
            # If expected values are provided, search for matching benchmark
            # NOTE: we intentionally do NOT require params to match exactly here,
            # because JMH may reorder or format params differently between runs.
            if expected_mode is not None or expected_benchmark is not None:
                for benchmark_run in results:
                    mode = benchmark_run.get('mode')
                    benchmark = benchmark_run.get('benchmark', '')
                    params = benchmark_run.get('params', {})
                    
                    # Check if this benchmark matches all expected criteria
                    if expected_mode is not None and mode != expected_mode:
                        continue
                    if expected_benchmark is not None and benchmark != expected_benchmark:
                        continue
                    
                    # Found matching benchmark
                    primary_metric = benchmark_run.get('primaryMetric', {})
                    score = primary_metric.get('score')
                    
                    if score is None or mode is None:
                        return None, "Could not find 'primaryMetric.score' or 'mode' in matching benchmark result."
                    
                    return {"score": score, "mode": mode, "benchmark": benchmark, "params": params}, None
                
                # No matching benchmark found
                return None, f"No matching benchmark found: mode={expected_mode}, benchmark={expected_benchmark}"
            
            # No expected values provided, use first result
            benchmark_run = results[0]
            primary_metric = benchmark_run.get('primaryMetric', {})
            score = primary_metric.get('score')
            mode = benchmark_run.get('mode')
            benchmark = benchmark_run.get('benchmark', '')
            params = benchmark_run.get('params', {})
            
            if score is None or mode is None:
                return None, "Could not find 'primaryMetric.score' or 'mode' in JMH result."
            
            return {"score": score, "mode": mode, "benchmark": benchmark, "params": params}, None
        except Exception as e:
            return None, f"Error parsing JMH result file: {e}"

    def _run_jmh(self, repo_name, project_root, task_id, output_json_path):
        """
        Internal function to run a specific JMH test.
        
        Args:
            repo_name: Repository name (e.g., 'kafka')
            project_root: Path to project root
            task_id: Task ID (required, used to load jmh_case and jmh_params from PerfOpt JSON)
            output_json_path: Path to output JSON file
        """
        script_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'Scripts')
        jmh_script = os.path.join(script_dir, f"{repo_name}_jmh.sh")
        
        if not os.path.exists(jmh_script):
            return None, f"Failed to find JMH script at '{jmh_script}'"

        abs_output_path = os.path.abspath(output_json_path)

        # The script now takes: <project_root> <task_id> <json_file_output_path>
        # jmh_case and jmh_params are loaded from Dataset/PerfOpt/<repo>/<task_id>.json
        command = f"bash {jmh_script} {project_root} {task_id} {abs_output_path}"
            
        return_code, log = self._run_command(command)

        if return_code != 0:
            return None, f"Failed to run JMH script (Exit Code {return_code}).\nLog Tail:\n{log[-1000:]}"
        
        if not os.path.exists(abs_output_path):
            return None, f"JMH script did not produce result file at '{abs_output_path}'.\nLog Tail:\n{log[-1000:]}"
        
        # Return both the parsed result object AND the full raw log (for profiling extraction)
        parse_result, parse_error = self._parse_jmh_result(abs_output_path)
        
        if parse_error:
            return None, parse_error
        
        return {"result": parse_result, "log": log}, None

    def _run_build_for_benchmark(self, repo_name, project_root, initial_files):
        """
        Run the corresponding <repo>_build.sh script before benchmarking.
        This ensures that any required JMH artifacts are built.
        """
        script_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'Scripts')
        build_script = os.path.join(script_dir, f"{repo_name}_build.sh")

        if not os.path.exists(build_script):
            return f"Build script not found: {build_script}"

        # Determine build submodule from initial_files (first source path)
        if repo_name == "RoaringBitmap":
            build_args = f" {project_root}"
        else:
            if not initial_files:
                return "No initial_files provided to infer build submodule."
            primary_source_path = initial_files[0]
            build_submodule = primary_source_path.split('/')[0]
            build_args = f" {project_root} {build_submodule}"

        build_cmd = f"bash {build_script}{build_args}"
        logger.info(f"Running build before benchmark: {build_cmd}")
        return_code, log = self._run_command(build_cmd, cwd=None)

        if return_code != 0:
            return f"Build failed (exit code {return_code}).\nLog Tail:\n{log[-1000:]}"

        logger.info("Build before benchmark completed successfully.")
        return None

    def _reset_repo(self, project_root, task_id, dev_commit, initial_files):
        try:
            subprocess.run(["git", "reset", "--hard", dev_commit], cwd=project_root, check=True, capture_output=True)
            subprocess.run(["git", "clean", "-fdx"], cwd=project_root, check=True, capture_output=True)
            subprocess.run(["git", "reset", "HEAD~1"], cwd=project_root, check=True, capture_output=True)
            subprocess.run(["git", "restore", "--staged", *list(initial_files)], cwd=project_root, check=True, capture_output=True)
            subprocess.run(["git", "restore", *list(initial_files)], cwd=project_root, check=True, capture_output=True)
            logger.info("Repo reset to clean state.")
        except subprocess.CalledProcessError as e:
            logger.warning(f"Failed to reset repo: {getattr(e, 'stderr', b'').decode()}")

    def _load_org_score_from_csv(self, repo_name, task_id, patched_benchmark, patched_mode, patched_params):
        """
        Load org_score for the given task from Dataset/PerfOpt/<repo>/org_dev_scores.csv.

        Matching criteria:
        - case_id == task_id
        - benchmark == patched_benchmark
        - mode == patched_mode

        If params (string in CSV vs dict from patched JMH) do not match, log a warning
        but still return org_score.

        Returns:
            (org_score: float, error_msg: Optional[str])
        """
        org_scores_csv = os.path.join(
            os.path.dirname(os.path.abspath(__file__)),
            "Dataset", "PerfOpt", repo_name, "org_dev_scores.csv"
        )

        if not os.path.exists(org_scores_csv):
            return None, f"org_dev_scores.csv not found at: {org_scores_csv}"

        org_score = None
        csv_params_str = None

        try:
            with open(org_scores_csv, "r", encoding="utf-8") as f:
                reader = csv.DictReader(f)
                for row in reader:
                    case_id = row.get("case_id", "").strip()
                    benchmark = row.get("benchmark", "").strip()
                    mode = row.get("mode", "").strip()

                    if case_id != task_id:
                        continue
                    if benchmark != patched_benchmark:
                        continue
                    if mode != patched_mode:
                        continue

                    org_score_str = row.get("org_score", "").strip()
                    if not org_score_str:
                        return None, f"org_score missing for task_id={task_id} in {org_scores_csv}"

                    try:
                        org_score = float(org_score_str)
                    except ValueError:
                        return None, f"Invalid org_score '{org_score_str}' for task_id={task_id} in {org_scores_csv}"

                    csv_params_str = (row.get("params") or "").strip()
                    break
        except Exception as e:
            return None, f"Failed to read org_dev_scores.csv at {org_scores_csv}: {e}"

        if org_score is None:
            return None, (
                f"No matching baseline row found in org_dev_scores.csv for "
                f"task_id={task_id}, benchmark={patched_benchmark}, mode={patched_mode}"
            )

        # Compare params (string vs dict) and warn if they don't match, but do not fail
        try:
            if patched_params:
                patched_params_str = ", ".join(
                    f"{k}={v}" for k, v in sorted(patched_params.items())
                )
            else:
                patched_params_str = ""

            if csv_params_str and patched_params_str and csv_params_str != patched_params_str:
                logger.warning(
                    "Params mismatch between org_dev_scores.csv and patched JMH result for "
                    f"task_id={task_id}, benchmark={patched_benchmark}, mode={patched_mode}. "
                    f"csv_params='{csv_params_str}', patched_params='{patched_params_str}'"
                )
        except Exception as e:
            logger.warning(f"Warning: failed to compare params for task_id={task_id}: {e}")

        return org_score, None

    def execute(self, task, patch_path, current_attempt):
        """
        Returns: (normalized_score, error_msg)
        """
        logger.info("\n--- Calling Benchmarking ---")
        task_id = task['id']
        repo_name = task['project']
        project_root = task['project_root']
        dev_commit = task['dev_commit']
        initial_files = task['initial_files']

        # Check if patch_path is provided
        if not patch_path:
            return None, "No patch path provided for benchmarking."

        # Use the same path as the diff file, but with .json extension
        # Replace .diff extension with .json, keeping the same directory and base name
        patched_json_path = os.path.splitext(patch_path)[0] + ".json"
        # Ensure the directory exists
        os.makedirs(os.path.dirname(patched_json_path), exist_ok=True)

        # --- 2. Apply Patch ---
        self._reset_repo(project_root, task_id, dev_commit, initial_files)
        try:
            subprocess.run(["git", "apply", os.path.abspath(patch_path)], cwd=project_root, check=True, capture_output=True)
            logger.info(f"Applied patch: {patch_path}")
        except subprocess.CalledProcessError as e:
            return None, f"Failed to apply patch: {getattr(e, 'stderr', b'').decode()}"

        # --- 3. Build Project Before Benchmark ---
        build_error = self._run_build_for_benchmark(repo_name, project_root, initial_files)
        if build_error:
            return None, f"Build before benchmark failed: {build_error}"
        
        # --- 4. Run Patched Benchmark (Clean Run) ---
        logger.info(f"Running patched benchmark (Clean Run, Attempt {current_attempt})...")
        patched_out, error = self._run_jmh(repo_name, project_root, task_id, patched_json_path)
        if error:
             return None, f"Patched run error: {error}"
        
        patched_data = patched_out['result']
        patched_score = patched_data['score']
        patched_mode = patched_data['mode']
        patched_benchmark = patched_data.get('benchmark', '')
        patched_params = patched_data.get('params', {})
        
        # --- 4. Load org_score from Dataset/PerfOpt/<repo>/org_dev_scores.csv ---
        org_score, load_error = self._load_org_score_from_csv(
            repo_name=repo_name,
            task_id=task_id,
            patched_benchmark=patched_benchmark,
            patched_mode=patched_mode,
            patched_params=patched_params,
        )
        if load_error:
            return None, load_error

        logger.info(
            f"Benchmarking complete. Baseline (org_score from org_dev_scores.csv): {org_score:.2f}, "
            f"Patched: {patched_score:.2f} (mode={patched_mode}, benchmark={patched_benchmark})"
        )

        # --- 5. Calculate Score ---
        try:
            if 'thrpt' in patched_mode:  # Throughput: Higher is better
                normalized_score = patched_score / org_score
            else: # avgt/sample: Lower is better
                normalized_score = org_score / patched_score

            logger.info(f"Normalized score calculated: {normalized_score:.4f}")

            # --- 6. Save to CSV ---
            base_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "benchmark_results")
            os.makedirs(base_dir, exist_ok=True)
            csv_path = os.path.join(base_dir, "benchmark_scores.csv")
            try:
                need_header = (not os.path.exists(csv_path)) or (os.path.getsize(csv_path) == 0)
                with open(csv_path, 'a', newline='') as f:
                    writer = csv.writer(f)
                    if need_header:
                        writer.writerow(["task_id", "dev_commit", "patch_path", "current_attempt", "normalized_score"])
                    writer.writerow([task_id, dev_commit, os.path.abspath(patch_path), current_attempt, normalized_score])
            except Exception as e:
                logger.warning(f"Warning: Failed to write CSV: {e}")

            # Return the score AND the profile string (if any)
            return normalized_score, None

        except Exception as e:
            return None, f"Error calculating score: {e}"
