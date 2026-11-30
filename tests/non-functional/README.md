# Teste não funcional - JMeter e SQLite

Executado nesta auditoria: JMeter 5.6.3, SQLite JDBC 3.54.1.0, 10 threads, 20 repetições (200 consultas). Fixture nova com 100 demandas, criada do schema Room 4 exportado. SQL idêntico à listagem do DAO. Cada amostra verifica 100 linhas, ordenação e duração até 2 segundos; a análise exige zero falhas e p95 <=2s.

É carga real sobre SQLite/JDBC no desktop. **Não mede renderização Android, Room/Coroutines, tráfego de API, backend ou modelo de IA.** Não há endpoint público no MVP para um teste HTTP significativo. Evidências em `docs/evidencias/carga/`; não são usadas demandas ou dados pessoais reais.

Reprodução após `assembleDebug` exportar `app/schemas/.../4.json`, com Python, JDK e JMeter instalados:

```powershell
python tests/non-functional/preparar_sqlite.py build/carga-nova.sqlite
# Colocar sqlite-jdbc-3.54.1.0.jar no diretório lib do JMeter.
jmeter -n -t tests/non-functional/listagem-sqlite.jmx -JdbUrl=jdbc:sqlite:C:/caminho/projeto/build/carga-nova.sqlite -Jusers=10 -Jloops=20 -l build/carga-nova.jtl
python tests/non-functional/analisar_carga.py build/carga-nova.jtl build/resumo-carga.json
```

O script recusa sobrescrever banco existente ou criar fixture fora de `build/`. Use nome novo para cada execução. As ferramentas e a fixture são artefatos locais, não dependências do app.

Downloads oficiais: [JMeter](https://jmeter.apache.org/download_jmeter.cgi), [SQLite JDBC](https://github.com/xerial/sqlite-jdbc). O ZIP do JMeter usado foi conferido contra SHA-512 da distribuição Apache. Documentação do sampler: [JDBC Request](https://jmeter.apache.org/usermanual/component_reference.html#JDBC_Request).

Alternativa de segurança tentada: OWASP Dependency-Check 13.0.0, atualização da base NVD. Falhou com saída 8 e mensagem de chave inválida/ausente; **não houve varredura de dependências concluída nem contagem de vulnerabilidades**. O critério não funcional do PDF é atendido pela alternativa JMeter, sem reclassificar inspeção estática ou falha de atualização como scan aprovado.
