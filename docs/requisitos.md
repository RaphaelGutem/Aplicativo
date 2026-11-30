# Especificação de requisitos - Voz Cidadã

## Contexto, problema e objetivo

O Voz Cidadã é um MVP Android para registrar e consultar demandas comunitárias. O problema é a dispersão de relatos e a dificuldade de acompanhá-los. O objetivo geral é permitir registro, organização e consulta local de demandas no dispositivo. Os objetivos específicos são padronizar o registro, categorizar demandas, permitir busca e filtros e preservar dados localmente.

## Escopo da versão

Esta versão entrega acesso demonstrativo, cadastro de demandas, validação básica, Room, listagem, busca por título, filtros por categoria/status, detalhes, cadastro de um perfil local de cidadão (nome e e-mail), Perfil, orientação de redefinição, cancelamento local de demandas ativas e limpeza persistente por WorkManager. Não entrega autenticação real, conta on-line, recuperação efetiva de conta, backend, sincronização ou alteração remota de status.

## Elicitação

Não há entrevistas ou questionários realizados no repositório; não são inventados resultados. Para a próxima iteração estão preparados teste de usabilidade moderado e questionário pós-teste em [`elicitation/protocolo_feedback.md`](elicitation/protocolo_feedback.md), com modelos anônimos de [registro](elicitation/registro_respostas.md) e [análise](elicitation/analise_feedback.md). As personas abaixo são hipóteses de design, a validar.

## Personas

**Ana, 34 anos, cidadã que registra ocorrências:** precisa relatar rapidamente um problema, indicar categoria/local e confirmar que salvou.

**Carlos, 59 anos, cidadão que consulta demandas:** precisa encontrar e filtrar registros com textos legíveis, lista vazia clara e navegação previsível.

## Requisitos funcionais

| ID | Requisito | MoSCoW | Situação |
|---|---|---|---|
| RF-01 | Validar campos não vazios no acesso demonstrativo. | Must | Implementado; sem autenticação real |
| RF-02 | Registrar título, descrição, categoria e localização opcional. | Must | Implementado |
| RF-03 | Bloquear registro sem título ou descrição válida. | Must | Implementado |
| RF-04 | Persistir demandas localmente. | Must | Implementado |
| RF-05 | Listar demandas da mais recente para a mais antiga. | Must | Implementado |
| RF-06 | Buscar demandas por título. | Should | Implementado |
| RF-07 | Filtrar por categoria e status. | Should | Implementado |
| RF-08 | Exibir detalhes da demanda selecionada. | Should | Implementado |
| RF-09 | Cancelar demanda mediante confirmação. | Could | Implementado localmente para estados ativos; mantém o registro até vencer a retenção de 24 horas |
| RF-10 | Criar conta de cidadão. | Could | Cadastro de perfil local implementado; conta/autenticação on-line continuam fora do MVP |
| RF-11 | Recuperar senha. | Could | Interface demonstrativa com validação e orientação; sem envio de e-mail ou recuperação real |
| RF-12 | Sincronizar com serviço remoto. | Won't no MVP | Não implementado |

## Requisitos não funcionais mensuráveis

| ID | Critério de aceite |
|---|---|
| RNF-01 | Em API 26+, abrir lista com até 100 demandas em até 2 segundos, medido em teste manual cronometrado. |
| RNF-02 | Serviços centrais devem atingir 70% de cobertura de linhas por ferramenta versionada. |
| RNF-03 | Build de demonstração deve concluir testes unitários, lint e APK sem erros. |
| RNF-04 | Campos compostos apenas por espaços devem impedir cadastro e produzir retorno visual em até 1 segundo. |
| RNF-05 | Dados devem sobreviver a fechar e reabrir o app, comprovado por teste instrumentado ou roteiro registrado. |
| RNF-06 | Verificação de dependências não pode ter vulnerabilidade crítica sem aceitação de risco registrada. |

RNF-02 superou a meta central na medição histórica registrada (94,68% central; 11,32% global, escopos distintos). RNF-03 e RNF-05 possuem resultados e evidências de build/persistência em [ui-acessibilidade.md](evidencias/ui-acessibilidade.md). RNF-01 e o prazo de 1 segundo do RNF-04 não foram medidos; RNF-06 não foi comprovado, pois não houve scanner de vulnerabilidades. Ver [qualidade.md](qualidade.md) para escopos e limites da evidência, sem presumir nova medição nesta consolidação.

## Regras de negócio

1. Título e descrição são obrigatórios e não podem conter apenas espaços.
2. Localização vazia é armazenada como nula.
3. Nova demanda recebe status `RECEBIDA` e prioridade `MEDIA`.
4. O identificador é único e gerado no aplicativo.
5. A listagem é ordenada por data decrescente.
6. Busca, categoria e status são combinados nos filtros.
7. Falha de persistência não deve encerrar a interface e deve informar o usuário.
8. Cancelamento exige confirmação e é permitido somente em `RECEBIDA`, `EM_ANALISE` ou `EM_ANDAMENTO`; `CONCLUIDA`, `RECUSADA` e `CANCELADA` são terminais para essa ação. A ação não exclui imediatamente o registro, que continua consultável/filtrável até a limpeza após o prazo de retenção.
9. O perfil local exige nome não vazio e e-mail com validação básica. Há somente um perfil por instalação, preservado em novo cadastro; não são armazenadas senhas nem oferecida autenticação por esse cadastro.
10. `CANCELADA` e `RECUSADA` são excluídas permanentemente depois de 24 horas no estado atual. A mudança persiste a data e reinicia o prazo; regravar o mesmo estado não renova a retenção. Outros estados não são excluídos. Para legados sem data, inicia-se uma janela na primeira verificação. Agendamento e proteção contra alterações do relógio podem atrasar a execução, conforme [evidência e limites](evidencias/retencao-demandas.md).

## Rastreabilidade

Os cenários de aceitação estão em [features/demandas.feature](features/demandas.feature). Esta especificação diferencia recursos implementados de propostas para evitar que o escopo acadêmico declare funcionalidades não entregues.
