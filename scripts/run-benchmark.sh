#!/usr/bin/env bash
set -euo pipefail
repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
classes_dir="$repo_root/target/benchmark-classes"
mkdir -p "$classes_dir"
mapfile -d '' sources < <(find "$repo_root/src/main/java/usp" \
    -type f -name '*.java' ! -path '*/Graph/*' ! -path '*/Graph2/*' \
    ! -name 'Main.java' ! -name 'Exercicio.java' -print0)
javac --release 21 -d "$classes_dir" "${sources[@]}"
cd "$repo_root"
java -cp "$classes_dir" usp.BenchmarkMain "$@"
