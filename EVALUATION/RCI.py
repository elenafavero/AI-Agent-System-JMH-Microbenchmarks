import json
import numpy as np
import os

def parse_jmh_json(filepath):
    """Organizza i dati JMH in un dizionario usando come chiave il nome del benchmark e i suoi parametri."""
    results = {}
    with open(filepath, 'r') as f:
        data = json.load(f)
    
    for run in data:
        name = run['benchmark']
        # Trasforma il dizionario dei parametri in una stringa ordinata per usarla come chiave
        params = str(sorted(run['params'].items()))
        key = (name, params)
        
        # Appiattisce i fork in un unico array lineare di campioni
        raw_data = []
        for fork in run['primaryMetric']['rawData']:
            raw_data.extend(fork)
            
        results[key] = np.array(raw_data)
    return results

# Carica i dati estratti dalle due run
#orig_dict = parse_jmh_json('./RxJava/Run3/slowdown/groupBy/groupBy_baseline.json')
#mut_dict = parse_jmh_json('./RxJava/Run3/slowdown/groupBy/groupBy_slowdown_error.json')

#orig_dict = parse_jmh_json('./t-digest/Run3/slowdown/add/add_baseline.json')
#mut_dict = parse_jmh_json('./t-digest/Run3/slowdown/add/add_slowdown_error.json')

orig_dict = parse_jmh_json('./streamalg/Run2/slowdown/casePlus/casePlus_baseline.json')
mut_dict = parse_jmh_json('./streamalg/Run2/slowdown/casePlus/casePlus_slowdown_error.json')

output_lines = []

header = "--- STATYSTICAL ANALYSIS (Bootstrap): Threshold 5% ---"
print(header)
output_lines.append(header)

np.random.seed(42)
n_iterations = 10000

# Cicla su tutte le configurazioni trovate nella run originale
for key, orig_samples in orig_dict.items():
    if key in mut_dict:
        mut_samples = mut_dict[key]
        benchmark_name, params_str = key
        
        # Semplifica la visualizzazione dei parametri
        p_dict = dict(eval(params_str))
        p_info = ", ".join([f"{k}={v}" for k, v in p_dict.items()])

        # Calcolo delle medie reali
        mean_orig = np.mean(orig_samples)
        mean_mut = np.mean(mut_samples)
        
        # Calcolo della differenza percentuale semplice delle medie (espressa come calo positivo)
        simple_thrp_diff = ((mean_orig - mean_mut) / mean_orig) * 100
        
        # Bootstrap loop per questa specifica configurazione
        bootstrap_ratios = []
        for _ in range(n_iterations):
            s_orig = np.random.choice(orig_samples, size=len(orig_samples), replace=True)
            s_mut = np.random.choice(mut_samples, size=len(mut_samples), replace=True)
            bootstrap_ratios.append(np.mean(s_mut) / np.mean(s_orig))
            
        # Calcolo RCI al 99% e Bug Size
        lower_rci = np.percentile(bootstrap_ratios, 0.5)
        upper_rci = np.percentile(bootstrap_ratios, 99.5)
        bug_size = (1 - upper_rci) * 100

        if bug_size > 5.0:
            verdict = "VERDICT -> [KILLED]  The benchmark is sensitive to the mutant!"
        else:
            verdict = "VERDICT -> [SURVIVED] Confused slowing down in the noise."
        

        results_block = (
            f"\nBenchmark: {benchmark_name.split('.')[-1]}\n"
            f"Configuration: [{p_info}]\n"
            f" -> Original Mean: {np.mean(orig_samples):.2f} ops/s | Mutated Mean: {np.mean(mut_samples):.2f} ops/s\n"
            f" -> 99% RCI: [{lower_rci:.4f}, {upper_rci:.4f}]\n"
            f" -> Bug Size: {bug_size:.2f}%\n"
            f"{verdict}\n"
            f"{'-'*60}"
        )

        print(results_block)
        output_lines.append(results_block)

# === SALVATAGGIO SU FILE ===
#output_filepath = './RxJava/Run3/slowdown/groupBy/groupBy_results_error.txt'
#output_filepath = './t-digest/Run3/slowdown/add/add_results_error.txt'
output_filepath = './streamalg/Run2/slowdown/casePlus/casePlus_results_error.txt'



# Crea la cartella di destinazione se per caso non dovesse esistere
os.makedirs(os.path.dirname(output_filepath), exist_ok=True)

# Scrive tutte le linee accumulate nel file di testo
with open(output_filepath, 'w') as f_out:
    f_out.write("\n".join(output_lines))
        