import csv
import json
import math
import sys
from pathlib import Path

rows = list(csv.DictReader(Path(sys.argv[1]).open(encoding="utf-8-sig")))
if not rows:
    raise SystemExit("Relatório vazio; teste não comprovado")
elapsed = sorted(int(row["elapsed"]) for row in rows)
errors = sum(row["success"].lower() != "true" for row in rows)
duration = (max(int(r["timeStamp"]) + int(r["elapsed"]) for r in rows) - min(int(r["timeStamp"]) for r in rows)) / 1000
report = {"amostras": len(rows), "falhas": errors, "p95_ms": elapsed[math.ceil(.95*len(elapsed))-1], "max_ms": max(elapsed), "duracao_s": round(duration, 3), "throughput_consultas_s": round(len(rows)/duration, 2) if duration else None,
          "escopo": "SQL da listagem em SQLite desktop, schema Room 4, fixture de 100 demandas; não mede UI Android, IA ou API"}
Path(sys.argv[2]).write_text(json.dumps(report, indent=2, ensure_ascii=False)+"\n", encoding="utf-8")
print(json.dumps(report, ensure_ascii=False))
raise SystemExit(0 if errors == 0 and report["p95_ms"] <= 2000 else 1)
