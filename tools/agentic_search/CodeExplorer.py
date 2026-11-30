import os
import subprocess
import re
from tools.agentic_search.log_utils import get_logger

class CodeExplorer:
    """
    A utility class with tools to explore a local codebase.
    This class ensures its project_root is always an absolute path for robust checking.
    """
    def __init__(self, project_root):
        # The initial assignment goes through the setter, which resolves the path.
        self.project_root = project_root
        self.logger = get_logger()

    @property
    def project_root(self):
        """Getter for the project root."""
        return self._project_root

    @project_root.setter
    def project_root(self, value):
        """
        Setter for project_root that always resolves and stores it as an
        absolute path. This fixes the bug where relative and absolute paths
        were being incorrectly compared.
        """
        self._project_root = os.path.realpath(value)

    def _is_safe_path(self, path):
        """
        Security check to prevent directory traversal. Now compares two absolute paths.
        """
        resolved_path = os.path.realpath(os.path.join(self.project_root, path))
        # Check if the resolved path starts with the project root's real path
        # Also ensure to add a path separator to avoid partial matches (e.g. /path/to/project-foo matching /path/to/project)
        return resolved_path.startswith(self._project_root + os.sep) or resolved_path == self._project_root


    def _run_command(self, cmd_args):
        """
        Helper to run a command securely *without* shell=True.
        cmd_args should be a list, e.g., ["grep", "-r", "mySymbol", "."]
        """
        try:
            # We run from the project_root
            result = subprocess.run(cmd_args, cwd=self.project_root, check=True, capture_output=True, text=True, errors='ignore')
            return result.stdout
        except subprocess.CalledProcessError as e:
            # Grep/Find returns 1 if not found, which is not a true error for us
            if e.returncode == 1: 
                return "Info: No results found."
            return f"Error: Command failed with code {e.returncode}\n{e.stderr}"
        except Exception as e:
            return f"Error: {e}"

    def list_files(self, directory="."):
        """Lists files and directories in a given sub-directory."""
        self.logger.info(f"--- [CodeExplorer] list_files - Listing contents of directory: '{directory}' ---")
        if not self._is_safe_path(directory):
            return "Error: Directory traversal is not allowed."
        try:
            full_path = os.path.join(self.project_root, directory)
            return "\n".join(os.listdir(full_path))
        except Exception as e:
            return f"Error: {e}"

    def list_module_layout(self):
        """
        Lists the top-level module/layout structure of the current project root.

        Heuristic (project-agnostic):
        - For each immediate subdirectory of project_root:
          - If it contains a pom.xml, mark it as a Maven module.
          - Otherwise, mark it as a generic directory.
        - Also detects common Java source roots:
          - src/main/java, src/test/java at the project root
          - <module>/src/main/java and <module>/src/test/java for each top-level module.

        This is intended to give the language model a quick overview of how the
        repository is organized, without hard-coding any particular project name.
        """
        self.logger.info(f"--- [CodeExplorer] list_module_layout - Analyzing project layout at root '{self.project_root}' ---")
        lines = []
        try:
            entries = os.listdir(self.project_root)
        except Exception as e:
            return f"Error: Failed to list project root: {e}"

        lines.append(f"Project root: {self.project_root}")
        lines.append("Top-level modules/directories:")

        module_dirs = []
        for name in sorted(entries):
            full_path = os.path.join(self.project_root, name)
            if not os.path.isdir(full_path):
                continue
            pom_path = os.path.join(full_path, "pom.xml")
            if os.path.exists(pom_path):
                lines.append(f"- {name}/ (maven-module)")
                module_dirs.append(name)
            else:
                lines.append(f"- {name}/")

        # Common Java source roots relative to project_root and its immediate modules
        source_roots = []
        # roots at project root
        for rel in ("src/main/java", "src/test/java"):
            if os.path.isdir(os.path.join(self.project_root, rel)):
                source_roots.append(rel)
        # roots within each top-level module
        for mod in module_dirs:
            for rel in ("src/main/java", "src/test/java"):
                rel_path = os.path.join(mod, rel)
                if os.path.isdir(os.path.join(self.project_root, rel_path)):
                    source_roots.append(rel_path)

        if source_roots:
            lines.append("")
            lines.append("Detected Java source roots:")
            for rel in sorted(source_roots):
                lines.append(f"- {rel}")

        return "\n".join(lines)

    def read_file(self, file_path):
        """Reads the content of a specific file."""
        self.logger.info(f"--- [CodeExplorer] read_file - Reading file '{file_path}' ---")

        if not self._is_safe_path(file_path):
            return "Error: File path is outside the project directory."

        full_path = os.path.join(self.project_root, file_path)
        try:
            with open(full_path, 'r', encoding='utf-8', errors='ignore') as f:
                return f.read()
        except FileNotFoundError:
            return f"Error: File not found at the resolved path: {full_path}"
        except Exception as e:
            return f"Error reading file {full_path}: {e}"

    def list_java_symbols(self, file_path: str) -> str:
        """
        Lists Java classes/interfaces/enums and method signatures in a given file.

        This helps the agent quickly understand what symbols are defined in a file
        without scanning the entire content.
        """
        self.logger.info(f"--- [CodeExplorer] list_java_symbols - Listing Java symbols in {file_path} ---")
        if not self._is_safe_path(file_path):
            return "Error: File path is outside the project directory."

        full_path = os.path.join(self.project_root, file_path)
        if not full_path.endswith(".java"):
            return "Error: list_java_symbols currently supports only .java files."

        try:
            with open(full_path, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except FileNotFoundError:
            return f"Error: File not found at the resolved path: {full_path}"
        except Exception as e:
            return f"Error reading file {full_path}: {e}"

        
        class_pattern = re.compile(r"^\s*(?:public|protected|private|static\s+)*(class|interface|enum)\s+(\w+)")
    
        method_pattern = re.compile(
            r"""^\s*(?:public|protected|private|static|final|synchronized|\s)*   # modifiers
                ([\w\<\>\[\]]+\s+)+                            # return type
                (?P<name>\w+)\s*\(                             # method name
            """,
            re.VERBOSE,
        )

        classes = []
        methods = []
        last_annotations = []
        in_block_comment = False    # flag to ignore multi line comments

        for idx, line in enumerate(lines, start=1):
            stripped = line.strip()

            # Skip empty lines
            if not stripped: 
                continue    

            # Handle block comments (/* ... */) to avoid picking up symbols inside comments
            if "/*" in stripped: 
                in_block_comment = True
            if in_block_comment:
                if "*/" in stripped: 
                    in_block_comment = False
                continue

            # Skip single-line comments  
            if stripped.startswith("//") or stripped.startswith("*"):
                continue

            # Collect contiguous annotation lines (e.g., @Test, @Override)
            if stripped.startswith("@"):
                last_annotations.append(stripped)
                continue

            # Class / interface / enum
            m_cls = class_pattern.search(line)
            if m_cls:
                kind, name = m_cls.group(1), m_cls.group(2)
                classes.append(f"{kind} {name}  (line {idx})")
                last_annotations = []
                continue

            # Method (very rough heuristic, but good enough for navigation)
            m_method = method_pattern.match(line)
            if m_method:
                method_name = m_method.group("name")
                if last_annotations:
                    ann = " ".join(last_annotations)
                    methods.append(f"{method_name}  (line {idx}, annotations: {ann})")
                else:
                    methods.append(f"{method_name}  (line {idx})")
                last_annotations = []

        out_lines = [f"File: {file_path}"]
        if classes:
            out_lines.append("Classes / Interfaces / Enums:")
            for c in classes:
                out_lines.append(f"- {c}")
        if methods:
            if classes:
                out_lines.append("")
            out_lines.append("Methods:")
            for m in methods:
                out_lines.append(f"- {m}")

        if not classes and not methods:
            out_lines.append("Info: No Java symbols (classes/methods) detected.")

        return "\n".join(out_lines)

    def find_definition(self, symbol_name):
        """Finds definitions of a class, interface, enum, or method using grep."""
        self.logger.info(f"--- [CodeExplorer] find_definition - Searching definition for: '{symbol_name}' ---")
        # Regex for: class, interface, enum, @interface, or method definitions.
        # We must escape user-provided symbol_name so that characters like [, (, ., etc.
        # do not break the grep -E pattern (which caused "Unmatched [" errors before).
        if not symbol_name:
            return "Error: symbol_name must be a non-empty string."

        escaped = re.escape(symbol_name)
        """
        pattern = (
            "(class|interface|enum|@interface|def|void|String|int|long|boolean|double|float|byte|short|char|"
            "static|final|public|private|protected) +"
            f"{escaped}"
            "[ \\t\\n]*[({{]"
        )
        """
        pattern = (
            r"(class|interface|enum|@interface|public|private|protected|static|\w+<.*?>|\w+)\s+"
            f"{escaped}"
            r"\s*[\(\{\<]"
        )
        cmd = ["grep", "-r", "-n", "-E", pattern, "--include=*.java", "--include=*.py", "."]
        return self._run_command(cmd)

    def find_usages(self, symbol_name):
        """Finds where a symbol is used using grep -F (fixed string)."""
        self.logger.info(f"--- [CodeExplorer] find_usages - Searching usages for: '{symbol_name}' ---")
        if not symbol_name:
            return "Error: symbol_name must be a non-empty string."
        # -F for fixed string (fast), -n for line number
        cmd = ["grep", "-r", "-n", "-F", symbol_name, "--include=*.java", "--include=*.py", "."]
        return self._run_command(cmd)

    def find_files_with_annotation(self, annotation: str):
        """
        Finds all lines containing a specific annotation (e.g., "@Test", "@Benchmark")
        using grep. Returns matching lines with file paths and line numbers.
        """
        self.logger.info(f"--- [CodeExplorer] find_files_with_annotation - Searching for annotation: '{annotation}' ---")
        if not annotation:
            return "Error: annotation must be a non-empty string."
        # -r for recursive, -n for line number, -i for case-insensitive
        # We ensure the annotation is followed by a space or parenthesis
        pattern = f"{annotation}(\\s|\\()"
        cmd = ["grep", "-r", "-n", "-i", "-E", pattern, "--include=*.java", "."]
        return self._run_command(cmd)
        
    def find_file_by_name(self, filename: str) -> str:
        """
        Finds the first file in the project that matches the given filename
        (e.g., "ProducerStateManagerTest.java").
        Uses 'find' command for exact, case-insensitive matching.
        """
        self.logger.info(f"--- [CodeExplorer] find_file_by_name - Searching for file: '{filename}' ---")
        # -iname for case-insensitive, -print for path, -quit to stop after first match
        cmd = ["find", ".", "-iname", filename, "-print", "-quit"]
        output = self._run_command(cmd)
        
        if "Error:" in output or "Info:" in output:
            return f"Info: File not found for '{filename}'."
        
        # 'find' returns "./path/to/file.java\n"
        # We must strip the leading "./" and trailing newline
        return output.strip().lstrip('./')

    def edit_code(self, file_path: str, search: str, replace: str) -> str:
        """
        Edit code by code block search & replace with **whitespace-insensitive** matching.

        Matching behavior:
        - Ignores all whitespace differences (spaces, tabs, newlines) between `search` and
          the target code in the file.
        - Finds the first contiguous region in the file whose non-whitespace characters
          match the non-whitespace characters of `search`, and replaces that region with
          `replace` (as-is).
        """
        if not self._is_safe_path(file_path):
            return "Error: File path is outside the project directory."

        full_path = os.path.join(self.project_root, file_path)

        def _normalize(s: str) -> str:
            """Remove all whitespace characters for loose matching."""
            return re.sub(r"\s+", "", s)

        try:
            with open(full_path, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()

            if not search:
                return "Error: Search block is empty."

            norm_search = _normalize(search)
            if not norm_search:
                return "Error: Search block has no non-whitespace characters."

            # Build a mapping from normalized indices back to original content indices
            norm_chars = []
            index_map = []  # normalized_index -> original_index
            for i, ch in enumerate(content):
                if ch.isspace():
                    continue
                norm_chars.append(ch)
                index_map.append(i)

            norm_content = "".join(norm_chars)

            start_norm_idx = norm_content.find(norm_search)
            if start_norm_idx == -1:
                return (
                    "Error: Search block not found in file (ignoring whitespace). "
                    "Tip: ensure you copied the exact original code block from a recent read_file result; "
                    "even small differences in imports or surrounding code will prevent a match."
                )

            end_norm_idx = start_norm_idx + len(norm_search) - 1
            orig_start = index_map[start_norm_idx]
            orig_end = index_map[end_norm_idx] + 1  # slice end (exclusive)

            new_content = content[:orig_start] + replace + content[orig_end:]

            with open(full_path, 'w', encoding='utf-8') as f:
                f.write(new_content)

            return "OK: Edit applied"
        except FileNotFoundError:
            return f"Error: File not found at the resolved path: {full_path}"
        except Exception as e:
            return f"Error: {e}"