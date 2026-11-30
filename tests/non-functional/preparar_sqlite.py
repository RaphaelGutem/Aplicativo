"""Fixture descartável criada do schema exportado pelo Room, nunca do banco do usuário."""
import json
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
target = Path(sys.argv[1]).resolve()
if not target.is_relative_to(ROOT / "build") or target.exists():
    raise SystemExit("Use um novo arquivo dentro de build/; não sobrescrevo bancos existentes.")
schema = json.loads((ROOT / "app/schemas/com.example.ajudacidado.data.local.AppDatabase/4.json").read_text(encoding="utf-8"))["database"]
target.parent.mkdir(parents=True, exist_ok=True)
with sqlite3.connect(target) as connection:
    for entity in schema["entities"]:
        connection.execute(entity["createSql"].replace("${TABLE_NAME}", entity["tableName"]))
    connection.executemany("INSERT INTO demandas (id,titulo,descricao,categoria,prioridade,status,localizacao,dataCriacao) VALUES (?,?,?,?,?,?,?,?)",
        [(f"load-{i:03}", f"Demanda de teste {i}", "Fixture sem dados pessoais", "OUTROS", "MEDIA", "RECEBIDA", None, i) for i in range(100)])
    connection.execute(f"PRAGMA user_version={int(schema['version'])}")
print(target)
