#!/usr/bin/env python3
"""Audita paginação, valores impressos e preservação da coleta oficial."""
import csv
import hashlib
import json
import re
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

import pdfplumber
from pypdf import PdfReader

ROOT = Path(__file__).resolve().parent
PDF = ROOT / "relatorio-final.pdf"
reader = PdfReader(PDF)
assert 3 <= len(reader.pages) <= 7, f"Paginação inválida: {len(reader.pages)}"
texts = [page.extract_text() for page in reader.pages]
assert all(text.strip() for text in texts), "Página vazia"
assert "??" not in "\n".join(texts), "Referência não resolvida"
assert all(abs(float(p.mediabox.width) - 595.276) < 1 and
           abs(float(p.mediabox.height) - 841.89) < 1 for p in reader.pages)
expected = list(csv.DictReader((ROOT / "dados/coleta-final-02/medias.csv").open()))
def rounded(v):
    return str(Decimal(v).quantize(Decimal('.01'), rounding=ROUND_HALF_UP)).replace('.', ',')
pattern = re.compile(r"(?<![\d,])(\d{1,3})\s+(\d{1,3})\s+(\d+,\d{2})\s+(\d+,\d{2})\s+(\d+,\d{2})(?!\d)")
actual = []
geometry = []
with pdfplumber.open(PDF) as pdf:
    for i, page in enumerate(pdf.pages, 1):
        text = page.extract_text()
        if "Tabela 1" in text and "G (%)" in text:
            actual.extend(pattern.findall(text))
        words = page.extract_words()
        assert words
        # Verifica a área imprimível; número no cabeçalho pode estar acima de 3 cm.
        assert min(w['x0'] for w in words) >= 82, (i, "margem esquerda")
        assert max(w['x1'] for w in words) <= 542, (i, "margem direita")
        assert min(w['top'] for w in words) >= 35, (i, "fora da página")
        assert max(w['bottom'] for w in words) <= 785.3, (i, "margem inferior")
        geometry.append({"pagina": i, "palavras": len(words),
                         "ultimo_texto_y_pt": round(max(w['bottom'] for w in words), 2)})
assert len(actual) == 101, f"Esperadas 101 proporções, encontradas {len(actual)}"
assert len({row[0] for row in actual}) == 101, "Proporção duplicada"
expected_rows = [(r['leitores'], r['escritores'], rounded(r['rw_ms']),
                  rounded(r['sl_ms']), rounded(r['ganho_percentual'])) for r in expected]
assert sorted(actual, key=lambda r: int(r[0])) == expected_rows, "Tabela diverge do CSV"
evidence = json.loads((ROOT / "gerados/validacao-dados.json").read_text())
for name, original in evidence['arquivos_sha256'].items():
    assert hashlib.sha256((ROOT / "dados/coleta-final-02" / name).read_bytes()).hexdigest() == original
assert "101 proporções" in "\n".join(texts)
assert "System.currentTimeMillis()" in "\n".join(texts)
assert "DISCUSSÃO E CONSIDERAÇÕES FINAIS" in texts[-1]
assert "FORMULÁRIO DE IDENTIFICAÇÃO" not in "\n".join(texts)
assert "REFERÊNCIAS" not in "\n".join(texts)
result = {"paginas": len(reader.pages), "tabela_proporcoes_unicas": len(actual),
          "valores_conferidos": 101 * 3, "csv_preservados": True,
          "identificacao": "template genérico autorizado pelo usuário",
          "geometria": geometry,
          "pdf_sha256": hashlib.sha256(PDF.read_bytes()).hexdigest()}
(ROOT / "gerados/validacao-pdf.json").write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n")
print(json.dumps(result, ensure_ascii=False, indent=2))
