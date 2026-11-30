# Testes unitários

Fontes reais: [`app/src/test/java`](../../app/src/test/java/), mantidas no source set convencional Android. Execução: `./gradlew testDebugUnitTest`. Cobertura e gate: `./gradlew jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage`.

Fakes isolam DAO, Repository e serviço de coleta; assertions verificam validação, efeitos no estado, erros, retenção, normalização e limites. O exemplo aritmético do template foi removido por não testar o produto. Não há testes ignorados ou asserts vazios para obter aprovação.
