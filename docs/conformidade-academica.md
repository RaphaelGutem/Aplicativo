# Conformidade acadêmica - auditoria e execução

## Fonte e base

Critérios extraídos e conferidos visualmente nas três páginas de `Descritivo_Projeto_Engenharia_Requisitos_Testes_Qualidade-v2.pdf`, disponibilizado pelo solicitante. Não se presume que o documento exija backend, autenticação real ou chat com IA: a IA conversacional é uma extensão solicitada separadamente. O PDF exige uso documentado de IA **na qualidade**.

Base inspecionada: main `47b3306`, com ícone/splash, cadastro local, cancelamento e retenção integrados. Working tree inicial: apenas alteração preexistente em `.gitignore`, preservada. Branch: `feat/conformidade-academica-chat`.

## Lacunas iniciais e ordem de execução

| Critério do PDF | Estado inicial | Evidência | Lacuna | Ação |
|---|---|---|---|---|
| Aplicação mobile, UI + banco e 3 módulos | CONCLUÍDO | Perfil local; cadastro de demandas; consulta/acompanhamento/cancelamento; Room 4 | Sem backend, compatível com opção mobile + banco | Preservar e validar fluxo real |
| 10 RF, 5 RNF e MoSCoW | PARCIAL | `requisitos.md`: 12 RF e 6 RNF | Mistura recursos planejados e implementados; evidência antiga | Atualizar escopo, métricas e rastreabilidade |
| 2 técnicas formais de elicitação | PARCIAL | Personas hipotéticas e questionário preparado | Questionário não aplicado; falta explicitar método e outra técnica aplicada | Análise de personas + benchmarking documental; manter coleta pendente |
| 5 histórias completas + Gherkin/.feature | PARCIAL | Seis cenários no arquivo de demandas | Não há cinco histórias identificadas com critérios completos | Documentar histórias reais e seus testes |
| Matriz ISO/IEC 25010 mensurável | PARCIAL | RNF e relatório antigo | Metas e resultados sem matriz atual coerente | Consolidar segurança, usabilidade, confiabilidade e desempenho |
| Unitários e integração reais | CONCLUÍDO | 47 unitários; Room/Worker instrumentados existentes | Um teste aritmético de template não exercita produto | Substituir por comportamento útil; preservar testes reais |
| E2E dos fluxos principais | PARCIAL | Compose com Repository fake + Room separado | Falta UI conectada a Room real em teste isolado | Acrescentar fluxo UI/Room sem apagar dados do app |
| EP/BVA aplicados | PARCIAL | Brancos/vazios e retenção 24h já testados | Matriz não rastreia todos os testes atuais | Formalizar classes, limites e IDs |
| Cobertura central >=70% | CONCLUÍDO na medição inicial | JaCoCo: 169/178 = 94,94%; global 212/1397 = 15,18% | Escopo omite CidadaoViewModel; novos fluxos precisam de medição | Incluir todos os ViewModels, medir novamente e criar gate |
| Métricas, densidade de bugs e análise estática | PARCIAL | Lint configurado | Sem registro sistemático de defeitos/denominador e dados atuais | Definir coleta reproduzível, sem inventar contagem histórica |
| K6/JMeter OU OWASP/Snyk | AUSENTE | Somente inspeção de segurança | Falta execução de uma alternativa válida | Executar ferramenta compatível com SQLite local |
| GitHub Actions push/PR, ativo e verde | PARCIAL | Main `47b3306`: run 46511340575 success | Push só na main; sem gate/artefatos de cobertura | Cobrir push/PR e verificar execução real da branch |
| Uso documentado de IA na qualidade | AUSENTE | Código e testes apoiados por Codex na sessão | Falta registro explícito verificável | Registrar apoio, exemplos, revisão e limites |
| README + badges/instruções | PARCIAL | README amplo e badge CI dinâmico | Badge de cobertura e resumo de resultados desatualizados | Atualizar com dados novos verificáveis |
| PDF <=8 páginas com sete tópicos | PARCIAL | PDF existente | Relatório congelado em base antiga, sem todas as seções | Regenerar fonte e PDF; renderizar e revisar páginas |
| Estrutura código/testes/docs | PARCIAL | Estrutura Android convencional | Correspondência com pastas do enunciado não explícita | Documentar equivalência sem mover fontes Android |
| Papéis técnicos por integrante | NÃO VERIFICADO | Quatro nomes no README | Não há confirmação dos papéis | Sinalizar para atribuição humana |
| Demonstração presencial e arguição individual | NÃO VERIFICADO | Roteiro e perguntas existentes | Dependem da banca/equipe | Atualizar apoio e manter ação humana explícita |

Sequência: requisitos/rastreabilidade; testes e cobertura; CI; não funcional; integração conversacional possível; relatório/evidências e validação final. Esta tabela registra a auditoria **inicial**; o fechamento com resultados reais será acrescentado após executar as etapas.

## Extensão conversacional solicitada

O solicitante confirmou nesta sessão que não existe backend/provedor disponível. A integração será preparada com contrato HTTPS, sem chave privada no Android e sem registrar automaticamente. O formulário permanece funcional enquanto não houver serviço real. Test doubles poderão validar o contrato e os estados, identificados como testes; não constituem uma IA conectada nem evidência de qualidade de um modelo.
## Fechamento final - relatório A a J

### A. Resumo

Concluída a auditoria dirigida pelos critérios do PDF, seguida de implementação e execução. Preservados design, três módulos funcionais, Room4, cancelamento/retenção, dados instalados e alterações locais. Acrescentados integração conversacional preparada, testes úteis, gate de cobertura, carga real e CI com emulador. Papéis da equipe confirmados pelo solicitante em [equipe.md](equipe.md). A revisão/aprovação humana não foi inventada.

### B. Implementações e arquivos de código

| Arquivos (relativos à raiz) | Mudança efetiva |
|---|---|
| app/src/main/java/com/example/ajudacidado/domain/model/ConversaDemanda.kt | Mensagens, papéis e rascunho revisável; contrato de serviço sem persistência |
| app/src/main/java/com/example/ajudacidado/domain/usecase/ConversarDemandaUseCase.kt | Valida histórico/limites/resposta; não acessa banco |
| app/src/main/java/com/example/ajudacidado/data/remote/AssistenteHttp.kt | POST HTTPS com limites/timeouts, sem redirects/credenciais no APK |
| app/src/main/java/com/example/ajudacidado/ui/NovaDemandaViewModel.kt | Estado de conversa, erros e cancelamento de resposta antiga |
| app/src/main/java/com/example/ajudacidado/ui/TelaNovaDemanda.kt | Consentimento, indisponibilidade honesta, chat preparado e revisão editável |
| app/src/main/java/com/example/ajudacidado/ui/TelaCadastroDemanda.kt | Reutilização do formulário e bloqueio de envio duplicado durante persistência |
| app/src/main/java/com/example/ajudacidado/MainActivity.kt | Navegação e gateway opcional; formulário padrão funciona sem serviço |
| app/src/main/AndroidManifest.xml | INTERNET e cleartext desabilitado; backup continua desabilitado |
| app/src/main/java/com/example/ajudacidado/data/local/AppDatabase.kt; app/schemas/.../4.json | Exportação do schema existente, sem mudar versão/colunas |
| app/build.gradle.kts | URL pública HTTPS opcional, escopo central ampliado e gate >=70% |
| .github/workflows/ci.yml | Push de branches, PR/main e manual; cobertura/artefatos e job instrumentado |

Testes Kotlin novos: ConversarDemandaUseCaseTest, ValidarCidadaoUseCaseTest, NovaDemandaViewModelTest (app/src/test); AssistenteHttpInstrumentedTest, FluxosRoomE2ETest e FormularioDemandaUiTest (app/src/androidTest). Alterados DemandaRepositoryImplTest e FluxosUiInstrumentedTest. Removido somente ExampleUnitTest, teste aritmético de template sem regra do produto; não se removeu teste real ou assertion para obter aprovação.

Carga e índices: tests/unit/README.md, tests/integration/README.md, tests/non-functional/{README.md,preparar_sqlite.py,listagem-sqlite.jmx,analisar_carga.py}. Dados sintéticos exclusivamente em fixture descartável de build.

### C. Matriz acadêmica final

Estados dizem respeito ao entregável e à evidência, não certificação ou aprovação pela banca. Recursos planejados não são contados como implementados.

| Requisito do PDF | Estado final | Evidência / limite / ação restante |
|---|---|---|
| Aplicação mobile funcional + banco e >=3 módulos | CONCLUÍDO | Perfil, registro, consulta/acompanhamento; Room real/E2E |
| Duas técnicas formais de elicitação | CONCLUÍDO | Personas hipotéticas e benchmarking documental aplicado; [método/fontes](elicitation/analise_documental.md). Não houve coleta real |
| Personas e problemática | CONCLUÍDO | Hipóteses identificadas em requisitos e análise documental |
| >=10 RF e >=5 RNF mensuráveis | CONCLUÍDO |15 RF,8 RNF com metas/resultado/limites; nem toda meta RNF está comprovada |
| Regras de negócio e MoSCoW | CONCLUÍDO | RN-01..12 e catálogo priorizado, escopo futuro explícito |
| >=5 histórias completas/aceite/Gherkin | CONCLUÍDO |6 histórias e dois .feature; mapeadas a JUnit/Compose, sem runner Cucumber |
| Matriz de qualidade ISO/IEC25010 | CONCLUÍDO | Segurança/usabilidade/confiabilidade/desempenho e manutenibilidade com metas; sem conformidade formal |
| Unitários com isolamento | CONCLUÍDO |60 aprovados; Fakes de interfaces/relógio/serviço |
| Integração real | CONCLUÍDO | Room/DAO, migrações, Worker, transações e reabertura instrumentados |
| E2E/pirâmide | CONCLUÍDO | Dois E2E UI/camadas/Room de arquivo; IA controlada de teste explicitamente declarada |
| EP/BVA e caixa-preta | CONCLUÍDO | Matriz CT-01..10, texto/chat/estados/24h e oráculos reais |
| >=70% linhas dos serviços centrais | CONCLUÍDO |241/259=93,05%; central ampliado, gate obrigatório. Global267/1568=17,03% |
| Métricas/densidade e análise estática | CONCLUÍDO | XMLs, lint e registro restrito1/2,336KLOC=0,428/KLOC; não inventa inventário histórico |
| K6/JMeter OU OWASP/Snyk | CONCLUÍDO | JMeter real200 consultas, zero erros, p95=10ms; SQLite desktop. Scanner não concluído |
| CI em push/PR ativa e verde | CONCLUÍDO | Run46519655778, código7e11990: dois jobs success;23 instrumentados API35 |
| Uso documentado de IA na qualidade | CONCLUÍDO | Registro real de apoio/testes/diagnósticos e limites; distinto da IA no app |
| README, badges e execução | CONCLUÍDO | README atualizado; badge CI dinâmico e cobertura local datada derivada de XML |
| Estrutura código/testes/docs | CONCLUÍDO | Equivalência Android documentada sem mover/duplicar fontes |
| PDF <=8 páginas com tópicos exigidos | CONCLUÍDO | Gerador lê qualidade.md;8 páginas renderizadas/inspecionadas; cópias idênticas em docs e output/pdf |
| Papéis técnicos, equipe <=6 | CONCLUÍDO | Quatro integrantes e atribuições fornecidas pelo solicitante |
| Demonstração e defesa individual | NÃO VERIFICADO | Roteiro/perguntas preparados; execução presencial depende de equipe/banca |

Extensão do usuário RF-13 (IA real no aplicativo): **PARCIAL**. Interface/contrato/testes preparados; provedor/backend inexistentes. RF-12 sincronização: AUSENTE por escopo Won't, não requisito de entrega mobile com banco local.

### D. Testes, resultados e falhas reais

| Execução | Resultado comprovado |
|---|---|
| testDebugUnitTest |60 aprovados,0 reprovados/erros/ignorados |
| lintDebug |0 erros e18 avisos não bloqueantes |
| assembleDebug / assembleDebugAndroidTest | Sucesso |
| jacocoCoreCoverageReport / jacocoTestDebugUnitTestReport |93,05% central e17,03% global |
| checkCoreCoverage | Sucesso; exige >=70% de linhas centrais e relatórios/classes não vazios |
| Runner ADB Android17/API37, Pixel_9_Pro |23/23,0 falhas; inclui2 E2E Room |
| connectedDebugAndroidTest no GitHub Android15/API35 |23/23; job success |
| JMeter5.6.3 + SQLite JDBC3.54.1.0 |200 consultas,0 falhas,p95=10ms,máximo253ms |
| OWASP Dependency-Check13.0.0 --updateonly | Falhou, saída8 na atualização NVD; scanner NÃO executou análise |
| Gerador PDF e inspeção |8 páginas, sem página vazia; todas renderizadas e revisadas visualmente |
| git diff --check | Sem erros no fechamento documental |

A primeira instrumentação local falhou por seletor Recebida ambíguo; a primeira CI estendida falhou por assertion fora da área visível em tela menor. Ambos os testes foram corrigidos e reexecutados sem remover assertions. D-01, envio duplicável enquanto callback pendente, foi corrigido no produto e tem regressão própria.

Não executados: provedor real/TLS de servidor, qualidade da IA, scanner CVE completo, coleta com usuários, TalkBack manual e cronometração completa da UI. JMeter não mede renderização ou API; não se usa sua p95 para declarar UI em10ms. Relatórios detalhados: [estratégia](estrategia_testes.md), [rastreabilidade](rastreabilidade.md) e [evidências](evidencias/README.md).

### E. CI/CD

Atualizado ci.yml com dois jobs, eventos push de qualquer branch, pull_request com base main e workflow_dispatch, permissões contents:read. Build: unitários/lint/APKs/relatórios/gate. Emulador: API35 e connectedDebugAndroidTest. Artefatos preservados mesmo em falha. **Não há CD/deploy ou release na Play Store**.

Verificação remota REAL: [46519655778](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46519655778), commit7e11990, ambos success. Metadados/logs em [ci-cd.md](evidencias/ci-cd.md). O run valida esse código; push documental posterior gera outra execução, sem atribuir a ela sucesso antes de verificar. O novo gatilho PR não foi disparado antes da abertura do PR.

### F. Banco e persistência

Preservadas tabelas demandas/cidadaos, versão4 e migrações1→2,2→3,3→4. Nenhuma coluna/migração nova, destructive migration ou exclusão de dados do usuário. Apenas exportado o schema para reproduzir fixture de carga. Testes integram UI até Room e reabrem arquivo isolado, validam perfil, registro, cancelamento e retenção. Não se declara nova execução de migração partindo de instalação versão1.

O serviço conversacional não recebe Repository; rascunho/transcrição não são gravados no Room. Somente confirmação chama o cadastro existente. Persistência/transação foram exercitadas em testes, não apenas inferidas da presença dos arquivos.

### G. Nova Demanda com IA

Implementados contrato HTTPS, estado/ViewModel, consentimento, conversa preparada, rascunho parcial/completo, revisão/correção e confirmação. Sem URL, cadastro manual fica disponível e o app explica a ausência de IA. Serviço não gera protocolo oficial nem persiste sozinho.

Sem chave privada no Android, HTTP/redirects bloqueados, certificados padrão, timeouts10s/15s, resposta até64KiB, histórico até20 mensagens e4.000 caracteres por mensagem. Logs/perfil/Room não são anexados. Validação estrutural não impede alucinações; proposta precisa revisão humana.

**Pendente confirmado pelo usuário:** backend/provedor, autenticação/autorização reais do proxy, limites de uso, segredo no servidor e política de privacidade. Nenhuma resposta de modelo real foi obtida. E2E usa serviço controlado identificado e verifica zero registros antes da confirmação. [Contrato completo](ia-conversacional.md).

### H. Documentação entregue

- Atualizados README.md, requisitos.md, estrategia_testes.md, qualidade.md e gerar_relatorio_qualidade.py.
- Criados historias_usuario.md, rastreabilidade.md, arquitetura.md, equipe.md, ia-conversacional.md, uso_ia_qualidade.md e esta matriz de conformidade.
- Elicitação: analise_documental.md; instrumentos anteriores preservados e vazios.
- BDD: demandas.feature ampliado e chat.feature novo.
- Revisados roteiro_demo.md, perguntas_defesa.md e índices/evidências de CI e segurança.
- Evidências reais: XMLs JaCoCo, métricas/badge local, resultados unitários, instrumentação ADB, metadados/extrato CI, JTL/resumo de carga, falha NVD e duas capturas inspecionadas.
- PDF final em docs/relatorio-qualidade-voz-cidada.pdf e output/pdf/relatorio-qualidade-voz-cidada.pdf;8 páginas e hashes idênticos.
- Gerador de métricas registra contadores reais; densidade é explicitamente observada/restrita a esta auditoria, não zero bugs.
- Documentos inteiramente novos e arquivos modificados são enumerados pelo diff da branch; nenhum AGENTS local foi adicionado.

### I. O que ainda falta para a entrega

1. **Revisão humana/merge:** revisar a branch/PR e decidir integração. Nenhum merge automático.
2. **Apresentação:** equipe realizar demonstração e arguição, revisar as respostas técnicas e usar os papéis já confirmados. Não há pendência de inventar atribuições.
3. **IA real (extensão solicitada):** fornecer backend/provedor e acesso seguro; validar perguntas, categorização, privacidade e respostas sem inventar dados. Integração online permanece pendente.
4. **Metas de qualidade ainda não demonstradas:** tempo de UI/feedback, teste manual TalkBack/teclado/outros aparelhos e scan de dependências com NVD/Snyk disponível. Lint/inspeção não equivalem a scanner.
5. **Usuários reais:** aplicar coleta consentida se desejada ou exigida pela banca. Não há participantes/respostas ou resultados empíricos. Duas técnicas analíticas estão documentadas, com fontes/hipóteses separadas.
6. **Não pendente:** cobertura central já supera70%, CI remota foi verificada verde, banco e E2E foram executados, PDF tem8 páginas. Cobertura global17,03% é limite conhecido, sem meta acadêmica global de70%.
7. Login/reset/sincronização/autorização de registros continuam fora do MVP; não se anuncia produção, certificação ou prestação oficial de serviço público.

### J. Git

Branch feat/conformidade-academica-chat, derivada de main47b3306. Commits de implementação/validação já publicados:963b1b7 (conversa/Room),56a2202 (carga),babc368 (CI/gate),7e11990 (DAO/teste em tela menor). O fechamento documental compõe um commit separado; seu SHA pode ser consultado no log da branch, sem autorreferência fictícia.

Nenhum merge/force push, nenhuma alteração direta na main ou em configurações Git. .gitignore mantém a alteração preexistente, fora do stage/commit; AGENTS_Voz_Cidada.md permanece local/ignorado. Hashes desses arquivos foram conferidos e preservados. Temporários de renderização e ferramentas ficam fora dos commits. Push/PR finais serão informados após as operações reais.
