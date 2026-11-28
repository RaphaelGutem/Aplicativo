# Avaliação estática de segurança

Executada em 28/11/2026 no código-fonte versionado. Esta é uma inspeção estática limitada; não substitui Snyk, OWASP Dependency-Check ou teste de penetração.

## Escopo e comandos reproduzíveis

- Busca por termos de segredos e credenciais no código-fonte: não foram encontrados `api_key`, `secret`, `password=`, `token=` ou `Bearer` fora de dependências/artefatos ignorados.
- Manifesto: não declara permissão de Internet, `usesCleartextTraffic` ou componentes exportados além da `MainActivity` lançadora.
- Persistência: o MVP usa apenas Room local e não armazena credenciais, pois o login é demonstrativo.
- Dependências: tentativa de gerar cobertura exigiu acesso ao Maven Central, indisponível no ambiente; por isso não foi possível executar scanner externo de dependências sem inventar resultado.

## Resultado

Não foi identificado segredo textual ou superfície de rede no código auditado. Permanecem riscos: backup Android está habilitado, não existe autenticação real, e não foi executado scanner de CVEs. Esses riscos estão documentados no relatório de qualidade.
