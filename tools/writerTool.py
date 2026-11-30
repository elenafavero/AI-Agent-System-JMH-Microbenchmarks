import os
import re
import shutil

class WriterTool:
    _is_first_call = True

    def __init__(self, project_dir: str, generated_benchmarks_dir: str):
        self.project_dir = project_dir
        self.generated_benchmarks_dir = generated_benchmarks_dir
    
    def write(self, benchmark_class_name: str, code: str, benchmark_package: str):

        if WriterTool._is_first_call:
            if os.path.exists(self.generated_benchmarks_dir):
                print(f"[WriterTool] Cleaning existing directory: {self.generated_benchmarks_dir}")
                shutil.rmtree(self.generated_benchmarks_dir)
            
            # Creiamo la struttura base iniziale
            os.makedirs(self.generated_benchmarks_dir, exist_ok=True)
            # Settiamo il flag a False così le chiamate successive non cancelleranno nulla
            WriterTool._is_first_call = False

        base_path = os.path.join(
            self.project_dir,
            "Generated_Benchmarks",
            "src", "main", "java", benchmark_package.replace('.', '/')
        )
        os.makedirs(base_path, exist_ok=True)

        file_path = os.path.join(base_path, f"{benchmark_class_name}.java")

        with open(file_path, "w", encoding="utf-8") as f:
            f.write(code)

        return file_path



    
    def create_name(self, class_name: str, method_name: str, params: list):
        safe_params = [sanitize_param(p) for p in params]

        if not params:
            suffix = "NoArgs"
        else:
            suffix = "With" + "".join(p.capitalize() for p in safe_params)

        benchmark_class_name = f"{class_name}{method_name.capitalize()}_{suffix}"
        return benchmark_class_name
    

def sanitize_param(p):
    p = p.replace("[]", "array")
    p = re.sub(r'[^A-Za-z0-9]', '', p)
    return p