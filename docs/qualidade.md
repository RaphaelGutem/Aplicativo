# Relatório de qualidade - Voz Cidadã

Consolidação documental: 30/11/2026, sobre a `main` em `3d58516`. Esta avaliação usa evidências já executadas e não declara certificação ISO/IEC 25010. Testes da aplicação e cobertura não foram reexecutados neste fechamento documental.

## Evidências reais

O MVP entrega acesso demonstrativo, Home, cadastro, persistência local, consulta, busca, filtros e detalhes, além de Perfil demonstrativo e orientação de redefinição de senha. Não há autenticação real, envio de e-mail, conta persistida, backend, sincronização, cancelamento ou limpeza automática de demandas.

A última validação da aplicação, registrada em [UI e acessibilidade](evidencias/ui-acessibilidade.md) na entrega `763c710` (código `03cecaf`), aprovou **25 testes unitários e 5 instrumentados** no Pixel_9_Pro, Android 17/API 37. `lintDebug`, `assembleDebug`, `assembleDebugAndroidTest` e `git diff --check` passaram. Há capturas reais de cadastro, lista, detalhes, Perfil, Redefinição e persistência após reinício. Esses resultados são anteriores a esta consolidação; não são novas execuções.

| Característica | Evidência | Limitação e ação |
|---|---|---|
| Segurança | Inspeção estática, dependências resolvidas, backup automático desabilitado e assinatura do APK local verificada; ver [relatório de segurança](evidencias/seguranca-estatica.md). | Scanner de vulnerabilidades não executado; Room sem criptografia de banco; login apenas demonstrativo. |
| Usabilidade | Componentes compartilhados, campos rotulados, validações, semântica básica, contraste medido e capturas com fonte a 130%. | Não houve teste com usuários reais nem teste manual com TalkBack; teclado virtual não validado visualmente. |
| Confiabilidade | Room, migração 1→2, tratamento de erro no ViewModel, DAO instrumentado, três testes de fluxo Compose e persistência real após reinício. | Testes de UI usam Repository fake e o DAO usa Room em memória; não cobrem todos os dispositivos ou falhas possíveis. |
| Desempenho | Consulta local ordenada pelo DAO. | Falta medição com volume de dados. |
| Manutenibilidade | Data/Domain/UI, Repository, use cases e CI. | Navegação por inteiros e estado em `remember`; evitar refatoração ampla no prazo. |

## Testes

| Nível | Evidência | Situação |
|---|---|---|
| Unitário | Use cases, modelos, Repository com Fake DAO, ViewModel e factory | 25 aprovados |
| Instrumentado | DAO Room in-memory, contexto Android e três testes Compose de fluxo | 5 aprovados no total; não somar novamente os três de UI |
| UI | Login/Perfil/Sair, Redefinição, vazio/cadastro/detalhes/retorno | Três dos cinco instrumentados; aprovados |
| Não funcional | Inspeção estática e medições pontuais de contraste | Scanner de vulnerabilidades e medição de carga/desempenho não executados |

Há casos válidos, campos ausentes/em branco, ordenação e falhas do Repository. A matriz de caixa-preta e as classes de equivalência estão em [estrategia_testes.md](estrategia_testes.md). Os cenários Gherkin são especificações de aceitação; o arquivo `.feature` não é uma suíte Cucumber executada.

## Cobertura: escopos distintos

Última medição JaCoCo 0.8.14 comprovada: entrega `6e1038c`, anterior às novas telas. Os XMLs locais foram consultados, sem regeneração nesta etapa.

| Relatório | Escopo medido | Linhas cobertas/total | Cobertura |
|---|---|---|---|
| `jacocoCoreCoverageReport` | `domain/model`, `domain/usecase`, `data/repository`, `DemandaViewModel*` (inclui factory e classes de coroutine) | 89/94 | **94,68%** |
| `jacocoTestDebugUnitTestReport` | Conjunto de classes Debug incluído no relatório global, incluindo Compose, tema e Room gerado | 98/866 | **11,32%** |

A meta de 70% dos serviços centrais foi superada **na medição central registrada**. O percentual central não descreve a aplicação inteira. Os percentuais não foram recalculados para as telas acrescentadas depois; não se atribui 94,68% à UI nem se afirma 70% global.

## Elicitação: preparação, sem coleta

Estão preparados teste de usabilidade moderado, questionário pós-teste e modelos de registro/análise em [elicitation/](elicitation/). **Não houve coleta com usuários reais:** não há participantes recrutados, respostas, amostra, resultados ou validação empírica das personas. As personas são hipóteses de design. Preparar duas técnicas não comprova sua aplicação.

## CI e evidência remota

`.github/workflows/ci.yml` executa testes unitários, lint e build em `push` para `main` e pull requests para `main`. Não executa instrumentados, cobertura ou scanner e não distribui o aplicativo (CI, sem CD automatizado).

O registro [ci-cd.md](evidencias/ci-cd.md) comprova execuções remotas bem-sucedidas [46397630287](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46397630287) (PR de segurança) e [46396962693](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46396962693) (push da main). Esses resultados não são validações locais nem confirmação de uma execução nova deste fechamento.

## Conciliação das branches antigas

| Origem inspecionada | Decisão documental |
|---|---|
| `feat/finalizacao-academica`, commit correto `6e7a8f5` | Aproveitados os casos de caixa-preta, vinculando-os às evidências atuais. A verificação de assinatura foi refeita somente sobre o APK já existente. O PDF antigo foi substituído por regeneração coerente com este fechamento. Não incorporar o texto antigo de CI não verificada. |
| `feature/cadastro-cidadao`, commits `367a636` e `0c72bd1` | Duplica e altera telas/navegação, mas também acrescenta cadastro, cancelamento, WorkManager/limpeza e alterações Room. Não é integralmente redundante: esses acréscimos estão fora do MVP atual. Não integrar nem reintroduzir código. |
| `feature/design-system` | Os tokens têm patch equivalente já integrado; a imagem de referência possui o mesmo blob na main. Não há entrega adicional a incorporar. |

Não é necessário fazer merge integral dessas branches para consolidar as evidências. Esta branch contém apenas a adaptação documental; sua revisão e integração continuam manuais.

## Pendências para a entrega

1. Realizar a coleta consentida com usuários e analisar as respostas reais; depende de participação humana.
2. Executar um scanner de vulnerabilidades, registrar o resultado e tratar/aceitar riscos identificados; tarefa técnica ainda pendente, não substituída pela inspeção estática.
3. Revisar e aprovar esta consolidação/PDF e decidir sua publicação e integração. Não há push ou merge automático.

O MVP tem evidências técnicas de funcionamento. A documentação não declara concluídos os critérios acadêmicos que exigem coleta real ou scanner executado, nem conformidade formal de segurança ou acessibilidade.
