#!/usr/bin/env bash
# Recompila apenas o documento: não executa coleta nem altera os CSV.
set -euo pipefail
report_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
build_dir="$(mktemp -d /tmp/ep2-relatorio-build.XXXXXX)"
cd "$report_dir"
if command -v tectonic >/dev/null 2>&1; then
  tectonic --keep-logs --outdir "$build_dir" relatorio-final.tex
elif command -v latexmk >/dev/null 2>&1; then
  latexmk -pdf -interaction=nonstopmode -halt-on-error -outdir="$build_dir" relatorio-final.tex
elif command -v pdflatex >/dev/null 2>&1; then
  pdflatex -interaction=nonstopmode -halt-on-error -output-directory="$build_dir" relatorio-final.tex
  pdflatex -interaction=nonstopmode -halt-on-error -output-directory="$build_dir" relatorio-final.tex
else
  echo 'Instale Tectonic ou TeX Live com abntex2 (pdflatex/latexmk).' >&2
  exit 1
fi
if command -v pdfinfo >/dev/null 2>&1; then
  pages="$(pdfinfo "$build_dir/relatorio-final.pdf" | awk '/^Pages:/ {print $2}')"
  if (( pages < 3 || pages > 7 )); then
    echo "PDF com $pages páginas; permitido: 3 a 7. Revisar $build_dir." >&2
    exit 1
  fi
fi
cp "$build_dir/relatorio-final.pdf" "$report_dir/relatorio-final.pdf"
echo "PDF gerado: $report_dir/relatorio-final.pdf"
echo "Log de compilação: $build_dir/relatorio-final.log"
