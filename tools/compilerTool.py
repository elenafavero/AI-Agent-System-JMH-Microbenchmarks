import subprocess
import os


class CompileTool:
    def __init__(self, project_src_path: str):
        """
        project_src_path: the directory where the generated benchmarks are located 
        and where the Maven command will be run.
        -> /MicroBenchmarks/Generated_Benchmarks
        """
        self.project_src_path = project_src_path

    def run(self, benchmark_class_name: str, full_package: str):
        """
        Runs a Maven command in the project directory.
        It runs 'mvn compile'.
        """
        
        output_dir = os.path.join(self.project_src_path, "Generated_Benchmarks", "target", "classes")
        os.makedirs(output_dir, exist_ok=True)

        try:
            result = subprocess.run(
                [
                    "mvn",
                    f"-Dtest={full_package}.{benchmark_class_name}",
                    "compile"
                ],
                cwd=os.path.join(self.project_src_path, "Generated_Benchmarks"),
                capture_output=True,
                text=True
            )

            if result.returncode == 0:
                return {"success": True, "output": "Compilation successful"}
            else:
                return {"success": False, "output": result.stdout + "\n" + result.stderr}
        

        except Exception as e:
            return {"success": False, "output": str(e)}
