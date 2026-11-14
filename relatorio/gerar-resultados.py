#!/usr/bin/env python3
"""Valida a coleta oficial e gera figuras/tabela; nunca executa o benchmark."""
import csv
import hashlib
import json
import os
from collections import defaultdict
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

ROOT = Path(__file__).resolve().parent
DATA = ROOT / "dados/coleta-final-02"
D = Decimal


def br(value):
    return str(D(value).quantize(D("0.01"), rounding=ROUND_HALF_UP)).replace(".", ",")


def main():
    raw = list(csv.DictReader((DATA / "rodadas.csv").open()))
    means = list(csv.DictReader((DATA / "medias.csv").open()))
    groups, keys = defaultdict(list), set()
    assert len(raw) == 10100 and len(means) == 101
    assert (DATA / "CONCLUIDO").is_file() and not (DATA / "FALHOU").exists()
    metadata = dict(line.split("=", 1) for line in (DATA / "ambiente.txt").read_text().splitlines())
    assert metadata["modo"] == "completo"
    base = ROOT.parent / "src/main/java/usp/bd.txt"
    assert len(base.read_text().splitlines()) == 36242
    assert hashlib.sha256(base.read_bytes()).hexdigest() == metadata["base_sha256"]
    for row in raw:
        model = row["implementacao"]
        readers, writers, run, elapsed = (int(row[k]) for k in
            ("leitores", "escritores", "repeticao", "tempo_ms"))
        assert model in ("RW", "SL") and 0 <= readers <= 100
        assert readers + writers == 100 and 1 <= run <= 50 and elapsed > 0
        key = model, readers, run
        assert key not in keys
        keys.add(key)
        groups[model, readers].append(elapsed)
    assert len(groups) == 202 and all(len(v) == 50 for v in groups.values())
    means.sort(key=lambda row: int(row["leitores"]))
    assert [int(row["leitores"]) for row in means] == list(range(101))
    for row in means:
        readers = int(row["leitores"])
        assert int(row["escritores"]) == 100 - readers and int(row["repeticoes"]) == 50
        rw = D(sum(groups["RW", readers])) / 50
        sl = D(sum(groups["SL", readers])) / 50
        gain = 100 * (sl - rw) / sl
        for key, expected in (("rw_ms", rw), ("sl_ms", sl), ("ganho_percentual", gain)):
            assert abs(D(row[key]) - expected) <= D("0.000001"), (readers, key)

    out = ROOT / "gerados"
    out.mkdir(exist_ok=True)
    hashes = {p.name: hashlib.sha256(p.read_bytes()).hexdigest()
              for p in sorted(DATA.iterdir()) if p.is_file()}
    evidence = {"rodadas": len(raw), "grupos": len(groups), "repeticoes_por_grupo": 50,
        "proporcoes": len(means), "rw_menor": sum(D(r["rw_ms"]) < D(r["sl_ms"]) for r in means),
        "menor_ganho": min(means, key=lambda r: D(r["ganho_percentual"])),
        "maior_ganho": max(means, key=lambda r: D(r["ganho_percentual"])),
        "base_sha256": metadata["base_sha256"], "arquivos_sha256": hashes}
    (out / "validacao-dados.json").write_text(json.dumps(evidence, ensure_ascii=False, indent=2) + "\n")
    # Uma única tabela em dois painéis; cada proporção aparece exatamente uma vez.
    lines = [r"\begin{minipage}[t]{0.485\textwidth}\centering",
             r"\begin{tabular}[t]{@{}rrrrr@{}}\toprule",
             r"L & E & RW (ms) & SL (ms) & G (\%)\\\midrule"]
    for i, row in enumerate(means):
        if i == 51:
            lines += [r"\bottomrule\end{tabular}\end{minipage}\hfill%",
                      r"\begin{minipage}[t]{0.485\textwidth}\centering",
                      r"\begin{tabular}[t]{@{}rrrrr@{}}\toprule",
                      r"L & E & RW (ms) & SL (ms) & G (\%)\\\midrule"]
        lines.append(f"{row['leitores']} & {row['escritores']} & {br(row['rw_ms'])} & {br(row['sl_ms'])} & {br(row['ganho_percentual'])}" + r"\\")
    lines += [r"\bottomrule\end{tabular}\end{minipage}"]
    (out / "tabela-completa.tex").write_text("\n".join(lines) + "\n")
    os.environ.setdefault("MPLCONFIGDIR", "/tmp/ep2-matplotlib")
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from matplotlib.ticker import FuncFormatter
    plt.rcParams.update({"font.family": "DejaVu Serif", "font.size": 11,
                         "pdf.fonttype": 42, "axes.spines.top": False,
                         "axes.spines.right": False})
    readers = [int(r["leitores"]) for r in means]
    rw = [float(r["rw_ms"]) for r in means]
    sl = [float(r["sl_ms"]) for r in means]
    fig, ax = plt.subplots(figsize=(6.3, 3.15), layout="constrained")
    ax.plot(readers, rw, color="#14547e", lw=1.8, label="RW: Leitores e Escritores")
    ax.plot(readers, sl, color="#444444", lw=1.8, linestyle="--", label="SL: bloqueio exclusivo")
    ax.set(xlim=(0, 100), ylim=(0, 130), xlabel="Número de leitores (escritores = 100 − leitores)",
           ylabel="Tempo médio (ms)", xticks=range(0, 101, 10), yticks=range(0, 121, 20))
    ax.yaxis.set_major_formatter(FuncFormatter(lambda x, _: f"{x:g}".replace(".", ",")))
    ax.grid(axis="y", color="#dddddd", lw=.6)
    ax.legend(loc="lower left", frameon=False, fontsize=10)
    figures = ROOT / "graficos"
    figures.mkdir(exist_ok=True)
    fig.savefig(figures / "tempos-medios.pdf", metadata={"Title": "Médias das 101 proporções, 50 repetições"})
    fig.savefig(figures / "tempos-medios.png", dpi=200)
    plt.close(fig)
    print(json.dumps(evidence, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
