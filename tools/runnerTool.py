import subprocess
import os

class RunnerTool:
    def __init__(self, project_dir: str, jar_name="microbenchmarks-1.0-SNAPSHOT.jar"):
        self.project_dir = project_dir
        self.jar_name = jar_name

    def package(self):
        """Runs `mvn clean package` to build the JAR"""
        benchmark_dir = os.path.join(self.project_dir, "Generated_Benchmarks")
        try:
            result = subprocess.run(
                ["mvn", "clean", "package"],
                cwd=benchmark_dir,
                capture_output=True,
                text=True,
                timeout=600  # 10 minutes max, you can adjust
            )
            success = result.returncode == 0
            output = result.stdout + "\n" + result.stderr
            return {"success": success, "output": output}
        
        except Exception as e:
            return {"success": False, "output": str(e)}


    def run_jar(self, benchmark_filter=None):
        """Runs the generated JAR with Java"""
        jar_path = os.path.join(self.project_dir, "Generated_Benchmarks", "target", self.jar_name)
        if not os.path.exists(jar_path):
            return {"success": False, "output": f"JAR not found: {jar_path}"}
        benchmark_dir = os.path.join(self.project_dir, "Generated_Benchmarks")

        command = ["java", "-jar", jar_path]
        if benchmark_filter:
            command.append(benchmark_filter) # Aggiunge il filtro (es. il nome del file)
            # Super fast configuration for quick tests
            command.extend([
                "-f", "1",     # only 1 fork
                "-t", "1",     # 1 thread
                "-wi", "1",    # 1 warmup iteration
                "-i", "1",     # 1 test iteration
                "-r", "1s",    # each iteration lasts 1 second
                "-w", "1s"     # each warmup iteration lasts 1 second
            ])

        try:
            result = subprocess.run(
                command,
                cwd=benchmark_dir,
                capture_output=True,
                text=True,
                timeout=120  # you can adjust as needed
            )
        
            raw_output = result.stdout + result.stderr
            runtime_failed = self._jmh_runtime_failed(raw_output)

            compile_success = result.returncode == 0
            success = compile_success and not runtime_failed

            output_to_return = raw_output if success else self._extract_meaningful_error(raw_output)

            return {
                "success": success,
                "output": output_to_return,
            }
        except Exception as e:
            return {"success": False, "output": str(e)}


    def _jmh_runtime_failed(self, output: str) -> bool:
        failure_patterns = [
            "<failure>",
            "Benchmark error",
            "Exception",
            "ERROR at",
            "java.lang.RuntimeException",
        ]

        for line in output.splitlines():
            for pattern in failure_patterns:
                if pattern in line:
                    return True

        return False


    def _extract_meaningful_error(self, output: str) -> str:
            """Extracts the meaningful parts of the stack trace to avoid overwhelming the prompt."""
            lines = output.splitlines()
            meaningful_lines = []
            
            # Cerchiamo pattern comuni di errore Java/JMH
            # Prendiamo le righe che contengono "Exception", "Caused by", o errori JMH
            for i, line in enumerate(lines):
                if any(pat in line for pat in ["Exception", "Caused by:", "ERROR", "java.lang."]):
                    # Prendi la riga dell'errore e le 2 successive (spesso contengono la classe/riga)
                    meaningful_lines.extend(lines[i:i+3])
            
            if not meaningful_lines:
                # Se non troviamo nulla di specifico, prendiamo le ultime 20 righe
                return "\n".join(lines[-20:])
            
            # Rimuoviamo duplicati mantenendo l'ordine
            return "\n".join(list(dict.fromkeys(meaningful_lines))[:30]) # Max 30 righe selezionate