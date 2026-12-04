"""Extrai resultados reais, falha em relatórios vazios e gera badge local rastreável."""
from pathlib import Path
import datetime
import json
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / "docs/evidencias/auditoria"
DEST.mkdir(parents=True, exist_ok=True)
reports = {}
for task in ("jacocoCoreCoverageReport", "jacocoTestDebugUnitTestReport"):
    source = ROOT / f"app/build/reports/jacoco/{task}/{task}.xml"
    counter = next(c for c in ET.parse(source).getroot().findall("counter") if c.attrib["type"] == "LINE")
    covered, missed = int(counter.attrib["covered"]), int(counter.attrib["missed"])
    if covered + missed == 0:
        raise SystemExit("Cobertura sem classes: não é evidência válida")
    reports[task] = {"cobertas": covered, "total": covered+missed, "percentual": round(100*covered/(covered+missed), 2)}
tests = [ET.parse(path).getroot() for path in (ROOT / "app/build/test-results/testDebugUnitTest").glob("TEST-*.xml")]
if not tests:
    raise SystemExit("Não há resultados unitários")
unit = {key: sum(int(test.attrib[key]) for test in tests) for key in ("tests", "failures", "errors", "skipped")}
sources = list((ROOT / "app/src/main/java").rglob("*.kt"))
physical = sum(len(path.read_text(encoding="utf-8").splitlines()) for path in sources)
result = {"data_cliente": "2026-11-30", "cobertura": reports, "unitarios": unit,
          "linhas_fisicas_kotlin": physical, "defeitos_produto_registrados_nesta_auditoria": 1,
          "densidade_observada_por_kloc": round(1000/physical, 3),
          "metodo_densidade": "Um defeito de produto confirmado por inspeção e regressão (envio duplicado); linhas físicas Kotlin incluindo comentários/imports. Não é inventário histórico nem estimativa de defeitos desconhecidos."}
(DEST / "metricas.json").write_text(json.dumps(result, indent=2, ensure_ascii=False)+"\n", encoding="utf-8")
for task in reports:
    source = ROOT / f"app/build/reports/jacoco/{task}/{task}.xml"
    (DEST / f"{task}.xml").write_bytes(source.read_bytes())
pct = reports["jacocoCoreCoverageReport"]["percentual"]
color = "#287D3C" if pct >= 70 else "#A65200"
badge = f'''<svg xmlns="http://www.w3.org/2000/svg" width="300" height="24" role="img" aria-label="Cobertura central local: {pct:.2f}%">
<title>Cobertura central local em 30/11/2026: {pct:.2f}%</title>
<rect width="300" height="24" rx="4" fill="#3C4541"/><path d="M210 0H296Q300 0 300 4V20Q300 24 296 24H210Z" fill="{color}"/>
<g fill="white" font-family="Arial,sans-serif" font-size="12" text-anchor="middle"><text x="105" y="16">cobertura central (local)</text><text x="255" y="16">{pct:.2f}%</text></g></svg>'''
(DEST / "cobertura-central.svg").write_text(badge+"\n", encoding="utf-8")
print(json.dumps(result, ensure_ascii=False))
