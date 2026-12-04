# Especificação de requisitos - Voz Cidadã

## Contexto, problema e objetivo

O Voz Cidadã é um MVP Android para registrar e consultar demandas comunitárias. O problema é a dispersão de relatos e a dificuldade de acompanhá-los. O objetivo geral é permitir registro, organização e consulta local de demandas no dispositivo. Os objetivos específicos são padronizar o registro, categorizar demandas, permitir busca e filtros e preservar dados localmente.

## Escopo da versão

Esta versão entrega acesso demonstrativo, cadastro de demandas, validação básica, Room, listagem, busca por título, filtros por categoria/status, detalhes, perfil local de cidadão, orientação de redefinição, cancelamento e retenção por WorkManager. A coleta conversacional está preparada com contrato HTTPS, revisão editável e consentimento; sem backend configurado, o app informa indisponibilidade e mantém cadastro manual. Não entrega autenticação real, conta on-line, recuperação efetiva, backend/provedor de IA, sincronização ou alteração remota de status.

## Elicitação

Foram documentadas duas técnicas analíticas: modelagem de personas hipotéticas e benchmarking de orientações oficiais do Fala.BR/SP156, com método, fontes e decisões em [análise documental](elicitation/analise_documental.md). Não houve entrevistas, aplicação de questionário ou teste com usuários reais. O protocolo e os modelos de [registro](elicitation/registro_respostas.md) e [análise](elicitation/analise_feedback.md) continuam preparados e vazios. Não se confunde pesquisa de mesa com validação empírica das personas.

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
| RF-10 | Persistir perfil local de cidadão. | Could | Implementado; um perfil por instalação, sem autenticação |
| RF-11 | Orientar redefinição no MVP demonstrativo. | Could | Interface com validação e orientação; não recupera conta nem envia e-mail |
| RF-12 | Sincronizar com serviço remoto. | Won't no MVP | Não implementado |
| RF-13 | Coletar relato por chat com IA real. | Could (extensão solicitada) | Contrato/cliente/UI preparados; backend, provedor e autenticação pendentes |
| RF-14 | Revisar/corrigir proposta e confirmar antes de registrar. | Must para o chat | Implementado e automatizado com serviço de teste explícito; não prova IA real |
| RF-15 | Excluir Canceladas/Recusadas após retenção de 24 horas. | Must | Implementado e testado; relógio/reboot/Android podem atrasar execução |

## Requisitos não funcionais mensuráveis

| ID | Critério de aceite |
|---|---|
| RNF-01 | Abrir lista com até 100 demandas em até 2 segundos em API 26+; distinguir a meta de UI do orçamento de 2s para a consulta SQL. |
| RNF-02 | Serviços centrais devem atingir 70% de cobertura de linhas por ferramenta versionada. |
| RNF-03 | Build de demonstração deve concluir testes unitários, lint e APK sem erros. |
| RNF-04 | Campos compostos apenas por espaços devem impedir cadastro e produzir retorno visual em até 1 segundo. |
| RNF-05 | Dados devem sobreviver a fechar e reabrir o app, comprovado por teste instrumentado ou roteiro registrado. |
| RNF-06 | Verificação de dependências não pode ter vulnerabilidade crítica sem aceitação de risco registrada. |
| RNF-07 | Transporte do assistente: somente HTTPS, redirects desabilitados, timeouts 10s/15s e resposta de até 64 KiB; nenhuma chave de provedor no APK. |
| RNF-08 | Chat: no máximo 20 mensagens no histórico e 4.000 caracteres por mensagem; entradas fora dos limites não chamam o serviço. |

Medição atual: RNF-02 = 93,05% central (241/259); global 17,03% (267/1568), escopos distintos. O escopo central inclui Domain, Repositories, todos os ViewModels e helpers autorais do DAO, sem código Room gerado. RNF-03/RNF-05: 60 unitários, 23 instrumentados, lint/build aprovados e reabertura Room. RNF-01: JMeter mede SQL desktop (p95 10ms, máximo 253ms), não comprova o tempo de renderização Android. RNF-04 tem validação funcional, mas o limite de 1s não foi cronometrado. RNF-06 permanece não comprovado: a atualização OWASP/NVD falhou, sem scan concluído. RNF-07 é controle implementado/inspecionado e contrato testado, sem endpoint TLS real disponível; RNF-08 tem testes de limites. Evidências em [qualidade.md](qualidade.md).

## Regras de negócio

1. **RN-01:** Título e descrição são obrigatórios e não podem conter apenas espaços.
2. **RN-02:** Localização vazia é armazenada como nula.
3. **RN-03:** Nova demanda recebe status `RECEBIDA` e prioridade `MEDIA`.
4. **RN-04:** O identificador é único e gerado no aplicativo; não é protocolo de órgão público.
5. **RN-05:** A listagem é ordenada por data decrescente.
6. **RN-06:** Busca, categoria e status são combinados nos filtros.
7. **RN-07:** Falha de persistência deve produzir feedback; envio pendente não pode gerar cadastro duplicado por toque repetido.
8. **RN-08:** Cancelamento exige confirmação e é permitido somente em `RECEBIDA`, `EM_ANALISE` ou `EM_ANDAMENTO`; estados terminais não permitem a ação. Registro mantido até vencer retenção.
9. **RN-09:** Perfil exige nome/e-mail válidos, é único por instalação e não representa autenticação.
10. **RN-10:** Retenção de `CANCELADA`/`RECUSADA` usa data do estado e tempo verificável, reinicia em transição e não na regravação do mesmo estado. Outros estados preservados. Legados iniciam janela na primeira observação; reboot/relógio/Android podem atrasar. [Detalhes](evidencias/retencao-demandas.md).
11. **RN-11:** O assistente não persiste demandas; somente o clique explícito no formulário revisado chama o registro existente.
12. **RN-12:** Não fabricar categoria, localização, protocolo ou informações não fornecidas. Campo/categoria ausente exige esclarecimento no serviço e revisão; validar o enum não comprova ausência de alucinações.

## Rastreabilidade

Histórias em [historias_usuario.md](historias_usuario.md), Gherkin em [features/](features/) e vínculos RF/US/RN/CT/implementação em [rastreabilidade.md](rastreabilidade.md). Metas e resultados não são sinônimos: itens não medidos ou dependentes do serviço continuam explicitados.
