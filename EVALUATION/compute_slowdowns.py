import json
import os

# Definiamo i percorsi dei file
#input_filepath = './RxJava/Run2/slowdown/fromCallable/fromCallable_baseline.json'
#output_filepath = './RxJava/Run2/slowdown/fromCallable/fromCallable_thresholds.txt'

input_filepath = './t-digest/Run2/slowdown/compress/compress_baseline.json'
output_filepath = './t-digest/Run2/slowdown/compress/compress_thresholds.txt'

def process_benchmarks():
    # 1. Controllo se il file di input esiste
    if not os.path.exists(input_filepath):
        print(f"Errore: Il file {input_filepath} non esiste. Controlla il percorso!")
        return

    # 2. Caricamento del file JSON di JMH
    with open(input_filepath, 'r') as f:
        data = json.load(f)

    output_lines = []
    output_lines.append("=== RECONTO SLOWDOWNS GENERATI ===")
    
    # 3. Iterazione su tutti i benchmark presenti nel file
    for run in data:
        benchmark_name = run['benchmark'].split('.')[-1]
        params = run.get('params', {})
        p_info = ", ".join([f"{k}={v}" for k, v in params.items()])
        
        score = run['primaryMetric']['score']
        score_error = run['primaryMetric']['scoreError']
        
        # --- CALCOLI MATEMATICI ---
        # perc_error = scoreError / score
        perc_error = score_error / score
        
        # seconds_for_invocation = 1 / score
        seconds_for_invocation = 1.0 / score
        
        # Calcolo dei ritardi in secondi
        slowdown_10_sec = 0.1 * seconds_for_invocation
        slowdown_error_sec = perc_error * 3 * seconds_for_invocation
        
        # Conversione dei ritardi in NANOSECONDI (1 secondo = 1,000,000,000 nanosecondi)
        slowdown_10_nanos = slowdown_10_sec * 1e9
        slowdown_error_nanos = slowdown_error_sec * 1e9
        
        # --- FORMATTAZIONE OUTPUT ---
        block = (
            f"\nBenchmark: {benchmark_name}\n"
            f"Configurazione: [{p_info}]\n"
            f"  -> Score (Throughput): {score:.4f} ops/s (Error: ±{score_error:.4f})\n"
            f"  -> perc_error (scoreError / score): {perc_error:.6f} ({perc_error*100:.4f}%)\n"
            f"  -> seconds_for_invocation (1 / score): {seconds_for_invocation:.12f} s\n"
            f"  -> slowdown_10% : {int(round(slowdown_10_nanos))} ns\n"
            f"  -> slowdown_error (perc_error * 3): {int(round(slowdown_error_nanos))} ns\n"
            f"{'-'*50}"
        )
        output_lines.append(block)

    # 4. Unisci tutte le linee in un unico testo
    final_output = "\n".join(output_lines)

    # 5. Stampa a schermo (Console)
    print(final_output)

    # 6. Salvataggio su file di testo
    # Crea la cartella di destinazione se non esiste
    os.makedirs(os.path.dirname(output_filepath), exist_ok=True)
    with open(output_filepath, 'w') as out_f:
        out_f.write(final_output)
        
    print(f"\n[INFO] Risultati salvati con successo in: {output_filepath}")

if __name__ == "__main__":
    process_benchmarks()