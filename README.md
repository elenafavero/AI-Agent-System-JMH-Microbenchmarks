# Automatic JMH Microbenchmark Generation

This repository contains my master's thesis project in Computer Engineering at Politecnico di Torino. For a detailed explanation of the work, see the [full thesis (PDF)](Thesis_Elena_Favero.pdf).

## Overview

This project automates the creation of microbenchmarks for Java code. It analyzes a project, identifies candidate methods, and uses agents powered by a language model to generate JMH benchmarks. The pipeline then checks that the generated code compiles, runs, and measures meaningful behavior.

## How it works

When you run `pipeline.py`, the system:

1. Analyzes the selected Java project and extracts information about its classes, methods, and parameters.
2. Selects methods to benchmark using the planning agent.
3. Generates a JMH benchmark class for each selected method.
4. Writes the generated code to the output directory and checks that it compiles with Maven.
5. Packages the benchmarks into a JAR and runs them with JMH.
6. Verifies each generated benchmark. If compilation, execution, or verification fails, the system uses the result as feedback and retries up to the configured limit.

The project selection flags are defined in both `pipeline.py` and `agents/brainstorming.py`; `streamalg` is currently selected. When switching projects, update the flags and the corresponding absolute paths in both files so they remain consistent with each other and with the repository location on the machine running the program. The maximum number of generation attempts is set by `MAX_ATTEMPTS` in `agents/config.py`.

## Running the program

Python 3, Java, and Maven must be installed and available from the command line. From the repository root, create and activate a virtual environment, then install the dependencies:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

Set `OPENAI_API_KEY`, which `llm.py` uses to call the language model. You can export it in the terminal:

```bash
export OPENAI_API_KEY="your-api-key"
```

Before running the program, check `pipeline.py` and `agents/brainstorming.py` to ensure the flag for the desired project is enabled in both files. Update the corresponding absolute paths in both files to point to the correct locations. Then start the pipeline from the repository root:

```bash
python pipeline.py
```

The pipeline makes calls to the language model and runs the Maven and Java commands needed to generate, compile, and run the benchmarks. Logs are written to the `logs/` directory.
