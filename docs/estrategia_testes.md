# Estratégia de testes e técnicas de caixa-preta

Atualização de 30/11/2026 na branch feat/conformidade-academica-chat. Os resultados abaixo são execuções locais reais; CI remoto é registrado separadamente.

## Pirâmide e isolamento

- Unitários: Domain, Repositories, ViewModels e regras autorais do DAO, com Fakes para isolar acesso a dados/serviço.
- Integração: Room em memória e arquivos SQLite reais isolados; migrações, transações, perfil, cancelamento, retenção e reabertura.
- UI isolada: Compose com Repository fake, útil para validação e feedback; não é chamada de E2E de banco.
- E2E: FluxosRoomE2ETest liga telas, ViewModels, casos de uso, Repositories e arquivo Room real. Cobre perfil, login demonstrativo, registro, busca/filtros, detalhes, cancelamento e dados após reabertura.
- Contrato de IA: transporte/serviço controlados explicitamente em teste. Não há backend/provedor configurado nem avaliação de modelo real.
- Não funcional: JMeter/JDBC contra fixture SQLite derivada do schema Room exportado, não contra o banco do cidadão.

Fontes nos source sets app/src/test e app/src/androidTest; índices em tests/unit e tests/integration. JMeter e seus scripts em tests/non-functional. Nenhum código Android foi duplicado para criar uma estrutura artificial.

## Resultado local

| Verificação | Resultado |
|---|---|
| Unitários | 60 aprovados, zero falhas/erros/ignorados |
| Instrumentados Android 17/API37 | 23 aprovados, zero falhas; inclui dois E2E com Room real |
| Lint / APK Debug / APK de testes | Aprovados; lint zero erros, 18 avisos |
| Gate central | checkCoreCoverage exige >=70%, com dados/classes não vazios |
| JMeter | 200 consultas, 10 threads, zero falhas; p95 10ms, máximo253ms |

Instrumentação: [saída real](evidencias/auditoria/instrumentacao.txt). Métricas/contadores e XMLs: [auditoria](evidencias/auditoria/). Carga: [JTL e resumo](evidencias/carga/). Capturas mostram o modo manual e a indisponibilidade do assistente no app padrão.

A primeira execução E2E teve um seletor ambíguo entre item de menu e status da linha; foi restringido ao popup e reexecutado. O primeiro CI com emulador de tela menor encontrou uma assertion em elemento abaixo da dobra; o teste passou a rolar até a ação e usar o Perfil da navegação fixa. Não foram removidas assertions nem ignorados testes para obter aprovação.

## EP e BVA aplicados

A matriz [rastreabilidade.md](rastreabilidade.md) define CT-01 a CT-10, CT-NF-01 e CT-Q-01 a CT-Q-03, ligando RF/US/RN à implementação e classes de teste.

| Entrada/regra | Equivalências | Limites/oráculo |
|---|---|---|
| Título e descrição | Não branco válido; vazio e espaços inválidos | 0/1 caractere e Unicode; não persistir inválido |
| Localização | Ausente/vazia ou informada | Vazia vira null; nenhuma localização gerada |
| Perfil | Nome/e-mail válidos, inválidos e perfil já existente | Nome0/1/brancos; preservar perfil anterior |
| Consulta | Título encontra/não encontra; filtros compatíveis/incompatíveis | Lista e detalhe reais; data decrescente |
| Cancelamento | Três estados ativos/três terminais; confirmar/dispensar | Banco e data, não só retorno booleano |
| Retenção | Cancelada/Recusada e todos os demais estados | 24h−1ms, 24h, 24h+1ms; tempo monotônico também deve vencer |
| Chat | Histórico válido/inválido, ausência/falha/resposta inválida | 1/4000/4001 caracteres;20/21 mensagens; não chamar serviço inválido |
| Registro pendente | Novo envio versus retry após falha | Um callback durante pendência; retry liberado |

Não há máximo de texto no formulário manual; não se inventou um limite de negócio para fabricar BVA. Os limites de chat são de transporte. Relógio civil adiantado, recuo, reboot simulado, repetição e valores extremos da retenção também são exercitados.

## Cobertura e reprodutibilidade

| Escopo final | Linhas | Percentual |
|---|---|---|
| Central | 241/259 | 93,05% |
| Global Debug incluído | 267/1568 | 17,03% |

Escopo central explícito: Domain/model e use cases, implementações de Repository, todos os ViewModels/factories e helpers autorais de DemandaDao. Implementações Room _Impl geradas são excluídas somente desse escopo; infraestrutura Android, transporte HTTPS, Worker e Compose permanecem fora da definição de serviços centrais. O relatório global inclui UI/tema e Room gerado, excluindo R, BuildConfig e testes conforme a configuração versionada.

A medição histórica89/94 (94,68%) e98/866 (11,32%) pertence ao commit6e1038c, antes das extensões; não é comparada como se denominadores fossem iguais. A auditoria ampliou o escopo e guardou os contadores atuais. Não se alega70% da aplicação inteira.

Execução: ./gradlew testDebugUnitTest jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage. O script docs/registrar_metricas.py extrai contadores XML, quantidade de testes, linhas físicas e badge local; recusa relatórios vazios.

## Não funcional e limites

JMeter5.6.3/SQLite JDBC3.54.1.0, 100 demandas de fixture,10 threads×20 consultas. Cada amostra verifica100 linhas, ordenação e duração até2s; analisador exige zero falhas e p95<=2s. Mede SQL desktop, não renderização Android ou backend. O OWASP Dependency-Check13.0.0 falhou na atualização NVD por chave inválida/ausente; não houve scan concluído ou resultado de CVEs. A alternativa JMeter atende ao teste não funcional previsto no PDF.

Não houve coleta com usuários, TalkBack manual ou chamada a modelo de IA real. A atribuição da equipe foi fornecida pelo solicitante em equipe.md. Metas de tempo de UI e ausência de vulnerabilidades críticas continuam sem comprovação. Demonstração e arguição precisam de participação humana.
