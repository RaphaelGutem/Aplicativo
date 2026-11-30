# Uso de IA no apoio à qualidade

Registro da sessão de auditoria de 30/11/2026, executada com Codex. Não é registro de chamadas a um modelo dentro do aplicativo nem pesquisa com usuários.

| Apoio efetivamente realizado | Produto verificável | Revisão/limite |
|---|---|---|
| Leitura do enunciado e comparação com o repositório | `conformidade-academica.md`, com base e lacunas | Três páginas do PDF foram extraídas e inspecionadas visualmente; chat é extensão do usuário, não obrigação inferida do PDF |
| Identificação de limites e entradas inválidas | `ConversarDemandaUseCaseTest`, `ValidarCidadaoUseCaseTest` e EP/BVA documentados | Testes usam entradas reais do contrato: zero/brancos, 1/4000/4001 caracteres, 20/21 mensagens; sem asserts vazios |
| Fixtures e testes ponta a ponta | `FluxosRoomE2ETest`, banco UUID isolado e transporte de teste | UI/Room reais; serviço de coleta controlado explicitamente não representa IA real |
| Inspeção de concorrência | Bloqueio de envio duplicado em `TelaCadastroDemanda` e cancelamento de resposta antiga no ViewModel | Regressão confirma um envio pendente e retry após falha; não é garantia para todos os cenários possíveis |
| Diagnóstico de um teste E2E | Seletor do item Recebida restrito ao popup | Primeira execução: 22/23 aprovados por seletor ambíguo; após correção: 23/23. Falha era do teste, não contada como defeito de produto |
| Ajuste do teste ao emulador menor da CI | Rolagem até Acompanhar e uso da navegação Perfil visível | Run46517783216 falhou em visibilidade; as assertions foram preservadas e run46519655778 aprovou os23 instrumentados no Android15/API35 |
| Métricas e documentação | XML JaCoCo, badge extraído dos contadores, relatório de carga e PDF | Percentuais derivados de relatórios, não estimados pela IA; sem afirmar 70% global |

O código proposto foi inspecionado tecnicamente durante a execução e validado por compilação, lint, testes e evidências. A revisão/aprovação pelos integrantes e a arguição individual continuam humanas; não se atribui aos integrantes uma revisão que não foi registrada.

Limites: a IA pode sugerir requisitos incorretos ou testes superficiais. O PDF fornecido foi usado como fonte de critérios; funcionalidades e métricas foram confrontadas com código/execuções. Não foram inventados participantes, respostas, credenciais, protocolos, scanner aprovado ou serviço de IA em funcionamento.
