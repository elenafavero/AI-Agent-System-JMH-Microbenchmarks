#!/bin/bash

# ==========================================
# CONFIGURAZIONE PARAMETRI
# ==========================================
progetto="streamalg"
run="Run3"
cartella="streamFlatMap"

# Specifica dove si trova il file jar di bencher rispetto a dove lanci lo script
# Se è nella stessa cartella usa "./bencher-0.5.0-all.jar"
# Se è nella cartella superiore usa "../bencher-0.5.0-all.jar"
BENCHER_JAR="./bencher-0.5.0-all.jar"

# Costruiamo il percorso base dinamico
BASE_PATH="./${progetto}/${run}/slowdown/${cartella}"
OUTPUT_FILE="${BASE_PATH}/commands.txt"

# Crea la cartella se non esiste e azzera il vecchio commands.txt
mkdir -p "${BASE_PATH}"
> "$OUTPUT_FILE"

echo "Generazione della pipeline completa in corso in: ${OUTPUT_FILE}"

# ==========================================
# SCRITTURA DELLA PIPELINE NEL FILE
# ==========================================
cat << EOF >> "$OUTPUT_FILE"
BASE="${BASE_PATH}"
JAR="${BENCHER_JAR}"

# 1. Conversione da JSON a CSV con Bencher
echo "Fase 1: Conversione JSON -> CSV con Bencher..."
java -jar "\$JAR" -p "${progetto}" -pv 1.0.0 -i m1 -t 1 -out "\$BASE/${cartella}_baseline.csv" trans jmhResult -f "\$BASE/${cartella}_baseline.json"
java -jar "\$JAR" -p "${progetto}" -pv 1.0.0 -i m1 -t 1 -out "\$BASE/${cartella}_slowdown_10%.csv" trans jmhResult -f "\$BASE/${cartella}_slowdown_10%.json"
# java -jar "\$JAR" -p "${progetto}" -pv 1.0.0 -i m1 -t 1 -out "\$BASE/${cartella}_slowdown_error.csv" trans jmhResult -f "\$BASE/${cartella}_slowdown_error.json"

# 2. Processamento e pulizia dei file CSV nel loop
echo "Fase 2: Pulizia e ordinamento dei CSV..."
for f in ${cartella}_baseline \
         ${cartella}_slowdown_10% \
#        ${cartella}_slowdown_error \   <-- Questa riga viene ignorata!
         ; do
    (head -1 "\$BASE/\$f.csv"; tail -n +2 "\$BASE/\$f.csv" | sort) \\
    | sed 's/\\([0-9]\\),\\([0-9]\\)/\\1.\\2/g' \\
    > "\$BASE/\${f}_ready.csv"
done

# 3. Analisi delle variazioni di performance con PA
echo "Fase 3: Analisi con il tool PA..."
pa "\$BASE/${cartella}_baseline_ready.csv" "\$BASE/${cartella}_slowdown_10%_ready.csv" > "\$BASE/${cartella}_pa_10%.csv"
# pa "\$BASE/${cartella}_baseline_ready.csv" "\$BASE/${cartella}_slowdown_error_ready.csv" > "\$BASE/${cartella}_pa_error.csv"

# 4. Pulizia finale dei file intermedi _ready.csv
echo "Fase 4: Rimozione file intermedi _ready.csv..."
rm "\$BASE/${cartella}_baseline_ready.csv" \
    "\$BASE/${cartella}_slowdown_10%_ready.csv" \
#    "\$BASE/${cartella}_slowdown_error_ready.csv"

echo "Pipeline completata con successo per ${cartella}!"
EOF

echo "Fatto! Il file commands.txt ora include Bencher -> Loop -> PA."