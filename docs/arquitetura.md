# Arquitetura e correspondência do repositório

Aplicativo Android único em Gradle (`:app`), com três módulos **funcionais**, não três módulos Gradle:

| Módulo funcional | Implementação real | Persistência |
|---|---|---|
| Perfil de cidadão | Cadastro, validação e exibição na Home/Perfil | `cidadaos`, um perfil por instalação |
| Registro de demandas | Formulário, feedback e confirmação; preparação opcional do assistente | `demandas`, UUID local, Recebida/Média |
| Consulta e acompanhamento | Lista, busca, filtros, detalhes, cancelamento e retenção | Atualização de status/data; limpeza transacional |

Login e redefinição são demonstrativos e não são contados como autenticação real ou módulos de backend. O chat não é contado como um quarto módulo funcional concluído, pois o serviço externo está ausente.

```mermaid
flowchart TD
  UI[Compose / design system existente] --> VM[ViewModels]
  VM --> UC[Use Cases / interfaces Domain]
  UC --> REP[Repositories Data]
  REP --> DAO[DAO Room / transações]
  DAO --> DB[(SQLite Room 4)]
  WORK[WorkManager] --> UC
  VM --> CHAT[ConversarDemandaUseCase]
  CHAT --> HTTP[AssistenteHttp / HTTPS]
  HTTP -. integração pendente .-> PROXY[Proxy autenticado / provedor ainda ausentes]
```

O projeto mantém navegação por estados inteiros na Activity e estado de tela em Compose; não se declara aplicação integral de Clean Architecture ou migração para Navigation Component. A extensão reutiliza a arquitetura existente. `AssistenteDemanda` não recebe Repository e não consegue persistir por si; somente a confirmação chama o fluxo de registro.

## Banco

Room 4: demandas (dados do relato, status, criação, data do estado e checkpoints de retenção) e cidadão local. Migrações existentes 1→2, 2→3 e 3→4 preservadas. Esta tarefa **não altera schema nem versão**: apenas habilita exportação em `app/schemas/.../4.json`. Testes exercitam cadeia 2→4, migração 3→4, reabertura, estados terminais e perfil preservado; não se alega nova execução de uma instalação versão 1.

## Correspondência com o enunciado

| Entregável pedido | Localização Android utilizada |
|---|---|
| `/src` | `app/src/main/java`, `app/src/main/res` e Manifest |
| `/tests/unit` | Fontes em `app/src/test/java`; índice/comandos em `tests/unit/` |
| `/tests/integration` | Fontes em `app/src/androidTest/java`; índice em `tests/integration/` |
| `/tests/non-functional` | `tests/non-functional/`, JMeter e scripts executáveis |
| Workflows | `.github/workflows/ci.yml` |
| Relatório e diagramas | `docs/`, PDF em `output/pdf/`, também copiado em `docs/` |

Não foram duplicadas ou movidas fontes Kotlin para satisfazer uma convenção genérica que prejudicaria Gradle/Android Studio. A separação real dos source sets e a navegação pelos índices deixam os entregáveis localizáveis.
