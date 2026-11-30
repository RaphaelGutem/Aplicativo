# Validação de CI/CD

Data da verificação: 30/11/2026.

## Configuração inspecionada

Há um workflow: `.github/workflows/ci.yml` (`Android CI`). Ele dispara em `push` e `pull_request` direcionados à `main`, usa `ubuntu-latest`, JDK Temurin 17, cache do Gradle e permissões mínimas `contents: read`.

O único job (`Test and Build`) executa, nesta ordem:

1. `./gradlew testDebugUnitTest`
2. `./gradlew lintDebug`
3. `./gradlew assembleDebug`

A configuração cobre as verificações relevantes ao MVP sem etapas redundantes. Não há etapa de deploy/distribuição; portanto o projeto possui CI, não CD automatizado.

## Evidência remota verificada

Consulta somente leitura à API pública do GitHub Actions em 30/11/2026:

- [run 46397630287](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46397630287): evento `pull_request`, branch `qa/security-review`, commit `48cd657`, concluído com `success`.
- [run 46396962693](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46396962693): evento `push`, branch `main`, commit `c9c464c`, concluído com `success`.
- [run 46398003954](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46398003954): evento `push` em `main`, ainda `in_progress` no momento da consulta; não é contabilizado como sucesso.

## Equivalência local

Foram executados localmente `testDebugUnitTest`, `lintDebug` e `assembleDebug` com sucesso nesta revisão. Isso confirma a equivalência dos comandos, mas não substitui as execuções remotas acima.

## Limitações e recomendações

- O workflow não executa testes instrumentados porque requer emulador; manter como melhoria futura se houver tempo de CI disponível.
- Não publica APK como artefato nem realiza distribuição, o que é coerente com o escopo atual, mas deve ser adicionado se a disciplina exigir evidência baixável.
- Não inclui scanner de vulnerabilidades/dependências; adicionar somente após escolher uma ferramenta e definir a política para alertas.
