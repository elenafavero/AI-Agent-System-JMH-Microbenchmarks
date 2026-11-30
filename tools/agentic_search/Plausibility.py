import os
import re
import json
import subprocess
from tools.agentic_search.log_utils import get_logger

logger = get_logger()


class Plausibility:
    """
    A utility class that validates the directly edited code:
    1. Build the project.
    2. Run the unit tests.
    3. Generate and save a diff of code changes.
    """

    def _run_command(self, cmd, cwd=None, timeout=None):
        """
        Run a shell command and capture its output.
        
        Args:
            cmd: The shell command to run.
            cwd: Optional working directory.
            timeout: Optional timeout in seconds. If exceeded, returns a timeout code and log.
        """
        try:
            result = subprocess.run(
                cmd,
                shell=True,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                text=True,
                cwd=cwd,
                timeout=timeout,
            )
            return result.returncode, result.stdout
        except subprocess.TimeoutExpired as e:
            logger.warning(f"Command timed out after {timeout} seconds: {cmd}")
            stdout = e.stdout or ""
            return -1, f"[TIMEOUT] Command exceeded {timeout} seconds.\n{stdout}"

    def _generate_diff(self, project_root, target_paths, base_commit):
        logger.info("--- Generating final diff for plausible patch ---")
        paths = " ".join(target_paths) if target_paths else ""
        cmd = f"git diff {base_commit} -- {paths}" if paths else f"git diff {base_commit}"
        ret_code, output = self._run_command(cmd, cwd=project_root)
        if ret_code != 0:
            logger.warning(f"Error generating diff: {output}")
            return None
        return output

    def _save_patch(self, project, task_id, optimization_round, diff_content):
        """Saves the diff content to a file with naming pattern: taskid_roundnum.diff
        where roundnum starts from 1 (optimization_round 0 -> round 1, optimization_round 1 -> round 2, etc.)
        If file already exists, it will be overwritten.
        """
        try:
            output_dir = os.path.join("plausible_patches", project)
            os.makedirs(output_dir, exist_ok=True)

            base_name = f"{task_id}_{optimization_round}.diff"
            patch_filename = os.path.join(output_dir, base_name)

            with open(patch_filename, 'w', encoding='utf-8') as f:
                f.write(diff_content)

            logger.info(f"Successfully saved plausible patch to {patch_filename}")
            return patch_filename
        except IOError as e:
            logger.warning(f"Error saving patch file: {e}")
            return None

    def execute(self, repo_name, project_root, task_id, source_code_paths, unittest_file_path, optimization_round=0):
        logger.info("\n--- Calling Plausibility ---")
        # Direct edit mode: code has already been modified by OptimizationAgent via tools.
        # ALWAYS snapshot a diff BEFORE validation to support summarization of failures.
        diff_patch = self._generate_diff(project_root, source_code_paths, task_id)

        # If we cannot even generate a diff or there are no changes, treat this as a
        # build-side failure for the purposes of routing/debugging.
        if diff_patch is None:
            return "BUILD_FAILED", "Failed to generate diff patch.", None, None
        if not str(diff_patch).strip():
            return "BUILD_FAILED", "No code changes detected.", None, None

        if not source_code_paths or not unittest_file_path:
            return "BUILD_FAILED", "Missing source_code_paths or unittest_file_path for validation.", diff_patch, None

        primary_source_path = source_code_paths[0]
        build_submodule = primary_source_path.split('/')[0]
        test_submodule = unittest_file_path.split('/')[0]
        unit_test_name = os.path.splitext(os.path.basename(unittest_file_path))[0]
        
        script_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'Scripts')
        build_script = os.path.join(script_dir, f"{repo_name}_build.sh")
        test_script = os.path.join(script_dir, f"{repo_name}_test.sh")

        build_args = f" {project_root} {build_submodule}" if repo_name != "RoaringBitmap" else f" {project_root}"
        test_args = f" {project_root} {test_submodule} {unit_test_name}" if repo_name != "RoaringBitmap" else f" {project_root} {unit_test_name}"

        logger.info("Executing build script...")
        build_cmd = f"bash {build_script}{build_args}"
        logger.info(f"Build command: {build_cmd}")
        # Allow long-ish build time, but avoid hanging indefinitely
        build_code, build_log = self._run_command(build_cmd, timeout=900)
        if build_code != 0:
            return "BUILD_FAILED", f"[BUILD FAILED]\n{build_log}", diff_patch, None
        logger.info("Build successful.")

        logger.info("Executing test script...")
        test_cmd = f"bash {test_script}{test_args}"
        logger.info(f"Test command: {test_cmd}")
        # Tests should be shorter; if they hang too long, treat as failure
        test_code, test_log = self._run_command(test_cmd, timeout=600)
        
        if test_code == 0:
            logger.info("Tests passed. Generating and saving diff patch...")
            patch_path = self._save_patch(repo_name, task_id, optimization_round, diff_patch)
            return "PLAUSIBLE", f"[TEST PASSED]\nSaved patch to {patch_path}", diff_patch, patch_path
        else:
            return "TEST_FAILED", f"[TEST FAILED]\n{test_log}", diff_patch, None
