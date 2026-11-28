# Especificação de requisitos - Voz Cidadã

## Contexto, problema e objetivo

O Voz Cidadã é um MVP Android para registrar e consultar demandas comunitárias. O problema é a dispersão de relatos e a dificuldade de acompanhá-los. O objetivo geral é permitir registro, organização e consulta local de demandas no dispositivo. Os objetivos específicos são padronizar o registro, categorizar demandas, permitir busca e filtros e preservar dados localmente.

## Escopo da versão

Esta versão entrega acesso demonstrativo, cadastro, validação básica, Room, listagem, busca por título, filtros por categoria/status e detalhes. Não entrega autenticação real, cadastro de cidadão, cancelamento, WorkManager, backend, sincronização ou alteração remota de status.

## Elicitação

Não há entrevistas ou questionários realizados no repositório; não são inventados resultados. Para a próxima iteração ficam definidos: (1) entrevista semiestruturada com cidadãos e atendentes, para identificar dados mínimos, categorias e dificuldades; e (2) questionário on-line para priorizar recursos e medir clareza do fluxo. O protocolo deve registrar consentimento, perfil, data, respostas anonimizadas e decisões. As personas abaixo são hipóteses de design, a validar.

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
| RF-09 | Cancelar demanda mediante confirmação. | Could | Não implementado nesta branch |
| RF-10 | Criar conta de cidadão. | Could | Placeholder; não implementado |
| RF-11 | Recuperar senha. | Could | Placeholder; não implementado |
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

RNF-01, RNF-02, RNF-05 e RNF-06 são metas: este repositório ainda não contém evidência suficiente para afirmá-las atendidas.

## Regras de negócio

1. Título e descrição são obrigatórios e não podem conter apenas espaços.
2. Localização vazia é armazenada como nula.
3. Nova demanda recebe status `RECEBIDA` e prioridade `MEDIA`.
4. O identificador é único e gerado no aplicativo.
5. A listagem é ordenada por data decrescente.
6. Busca, categoria e status são combinados nos filtros.
7. Falha de persistência não deve encerrar a interface e deve informar o usuário.

## Rastreabilidade

Os cenários de aceitação estão em [features/demandas.feature](features/demandas.feature). Esta especificação diferencia recursos implementados de propostas para evitar que o escopo acadêmico declare funcionalidades não entregues.
