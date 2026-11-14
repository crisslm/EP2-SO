#!/usr/bin/env bash
set -euo pipefail
repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
temp_dir="$(mktemp -d)"
trap 'rm -rf -- "$temp_dir"' EXIT
bash "$repo_root/scripts/run-benchmark.sh" --smoke "$temp_dir/coleta"
python3 - "$temp_dir/coleta" <<'PY'
import csv, pathlib, statistics, sys
p = pathlib.Path(sys.argv[1])
raw = list(csv.DictReader((p/'rodadas.csv').open()))
summary = list(csv.DictReader((p/'medias.csv').open()))
assert len(raw) == 6 and len(summary) == 3
assert (p/'CONCLUIDO').exists()
assert 'smoke' in (p/'ambiente.txt').read_text()
for row in summary:
    r = int(row['leitores'])
    assert r in (0,50,100) and int(row['escritores']) == 100-r
    assert int(row['repeticoes']) == 1
    for model in ('RW','SL'):
        values = [float(x['tempo_ms']) for x in raw if x['implementacao']==model and int(x['leitores'])==r]
        assert len(values) == 1 and values[0] >= 0
        assert abs(float(row[model.lower()+'_ms']) - statistics.mean(values)) < 0.00001
print('PASS smoke CSV: proporções, rodadas, médias e identificação')
PY
javac --release 21 -cp "$repo_root/target/benchmark-classes" \
    -d "$repo_root/target/benchmark-classes" "$repo_root/src/test/java/usp/CollectionFailureChecks.java"
(cd "$repo_root" && java -cp "$repo_root/target/benchmark-classes" usp.CollectionFailureChecks "$temp_dir/falhou")
if bash "$repo_root/scripts/run-benchmark.sh" --smoke "$temp_dir/coleta" >"$temp_dir/rejection.log" 2>&1; then
    echo "FAIL diretório existente aceito" >&2
    exit 1
fi
echo "PASS proteção contra sobrescrita"
