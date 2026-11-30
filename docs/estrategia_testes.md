# Estratégia de testes e técnicas de caixa-preta

Consolidação em 30/11/2026 das evidências já executadas. Não houve nova execução de testes da aplicação nesta etapa documental.

## Pirâmide aplicada

- **Unitários:** modelos, validação, registro, repository e ViewModel com Fakes.
- **Integração:** DAO Room in-memory, executado no emulador via runner ADB.
- **UI instrumentada:** três testes Compose em `FluxosUiInstrumentedTest.kt`, com Repository fake para isolar os fluxos. Não equivalem a um teste de ponta a ponta com Room real.
- **Fluxo prático com Room real:** roteiro por ADB no emulador, com capturas de login, cadastro, lista, detalhes e reinício.

Último resultado comprovado: **25 testes unitários e 5 instrumentados aprovados**, incluindo três de UI, um DAO e um de contexto Android. `testDebugUnitTest`, `lintDebug`, `assembleDebug` e `assembleDebugAndroidTest` passaram; ver [ui-acessibilidade.md](evidencias/ui-acessibilidade.md), entrega `763c710`. O teste de busca/filtros não foi incluído nos três testes Compose; não se presume cobertura por existir um cenário Gherkin.

## Particionamento de equivalência e limites

| Regra | Classes de equivalência | Casos executados |
|---|---|---|
| Título | Válido não vazio; inválido vazio; inválido apenas espaços | Unitários e tela de cadastro desabilitada sem preenchimento |
| Descrição | Válida não vazia; inválida vazia; inválida apenas espaços | Unitários e tela de cadastro desabilitada sem preenchimento |
| Localização | Nula/vazia; texto válido | Unitários e cadastro real |
| Busca | Título correspondente; título inexistente | Implementação e cenário Gherkin; sem teste UI automatizado específico |

Os limites executados são comprimento zero e cadeia composta apenas por espaços. Não existem limites máximos de texto no produto; portanto, não se declara análise de máximo sem uma regra de negócio correspondente.

## Casos de caixa-preta e rastreabilidade

Matriz adaptada do commit `6e7a8f5`, sem importar as afirmações antigas de cobertura/CI. Os dados de teste não representam demandas reais de cidadãos.

| ID | Entrada/ação e resultado esperado | Evidência já existente e situação |
|---|---|---|
| CP-01 | Registrar título e descrição válidos; persistir e listar como Recebida | Teste Compose `cadastroBloqueiaBrancosESalvaDemandaQueAbreEmDetalhes` com fake; fluxo Room real em [cadastro-valido.png](evidencias/ui-captures/cadastro-valido.png) e [listagem.png](evidencias/ui-captures/listagem.png). Aprovado. |
| CP-02 | Deixar obrigatórios vazios; registrar permanece desabilitado | Mesmo teste Compose e [cadastro-inicial.png](evidencias/ui-captures/cadastro-inicial.png). Aprovado. |
| CP-03 | Título/descrição só com espaços; não persistir | `ValidarDemandaUseCaseTest`, `RegistrarDemandaUseCaseTest` e `DemandaViewModelTest`; descrição em branco também no teste Compose. Aprovado nos cenários implementados. |
| CP-04 | Consultar a demanda após registrar; lista contém o registro | Teste Compose com fake e [listagem.png](evidencias/ui-captures/listagem.png) com Room real. Aprovado. |
| CP-05 | Selecionar demanda, ler detalhes e retornar à lista | Teste Compose e [detalhes.png](evidencias/ui-captures/detalhes.png). Aprovado. |
| CP-06 | Encerrar/reabrir app, entrar e consultar; manter demanda | Roteiro real documentado em [ui-acessibilidade.md](evidencias/ui-acessibilidade.md) e [persistencia.png](evidencias/ui-captures/persistencia.png). Observado; não automatizado pelo teste Compose. |
| CP-07 | Tentar escolher categoria/status fora dos enums | UI não oferece valores arbitrários; caso não executado. Isso não prova resistência a corrupção de banco ou entrada externa. |

As imagens isoladas mostram estados; as afirmações de execução vêm dos testes e do roteiro registrado. [`features/demandas.feature`](features/demandas.feature) contém especificações BDD, não testes Cucumber executados.

## Cobertura

JaCoCo 0.8.14 foi configurado na entrega `6e1038c`. Última medição comprovada, anterior à UI adicionada posteriormente:

| Tarefa | Escopo | Linhas cobertas/total | Percentual |
|---|---|---|---|
| `jacocoCoreCoverageReport` | Modelos/use cases do domínio, implementação do Repository e `DemandaViewModel*`, incluindo factory/coroutines | 89/94 | **94,68%** |
| `jacocoTestDebugUnitTestReport` | Classes Debug incluídas no relatório global, inclusive UI/tema e código Room gerado | 98/866 | **11,32%** |

HTML/XML são gerados em `app/build/reports/jacoco/<tarefa>/`; configuração versionada em `app/build.gradle.kts`. Os relatórios locais foram consultados neste fechamento, sem executar novamente o JaCoCo. Os dois percentuais têm denominadores diferentes: a meta de 70% central foi superada na medição registrada, não no conjunto global. Não se declara que a adição de testes UI recalculou esses números.

## Limitações conhecidas

Não há coleta de usabilidade com participantes, scanner de vulnerabilidades, teste de carga, teste manual com TalkBack ou cobertura automatizada completa de busca/filtros, teclado e dispositivos. Ver [qualidade.md](qualidade.md) e os relatórios específicos em `docs/evidencias/`. Nenhuma dessas atividades é apresentada como executada.
