# Estratégia de testes e técnicas de caixa-preta

## Pirâmide aplicada

- **Unitários:** modelos, validação, registro, repository e ViewModel com Fakes.
- **Integração:** DAO Room in-memory, executado no emulador via runner ADB.
- **E2E equivalente:** roteiro automatizado por ADB no emulador, com screenshots de login, cadastro, lista, detalhe e reinício.

## Particionamento de equivalência e limites

| Regra | Classes de equivalência | Casos executados |
|---|---|---|
| Título | Válido não vazio; inválido vazio; inválido apenas espaços | Unitários e tela de cadastro desabilitada sem preenchimento |
| Descrição | Válida não vazia; inválida vazia; inválida apenas espaços | Unitários e tela de cadastro desabilitada sem preenchimento |
| Localização | Nula/vazia; texto válido | Unitários e cadastro real |
| Busca | Título correspondente; título inexistente | Implementação e cenário Gherkin; sem teste UI automatizado específico |

Os limites executados são comprimento zero e cadeia composta apenas por espaços. Não existem limites máximos de texto no produto; portanto, não se declara análise de máximo sem uma regra de negócio correspondente.

## Cobertura

A configuração AGP gerou a tarefa `createDebugUnitTestCoverageReport`, mas sua execução exigiu baixar `org.jacoco.agent:0.8.14` do Maven Central. A rede estava indisponível e o artefato não estava em cache. A alteração transitória foi removida para não degradar o build offline. A meta de 70% permanece não medida, não concluída.
