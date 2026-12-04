# 1. Visão do produto e equipe

**Voz Cidadã (repositório Ajuda_Cidadao)** - Engenharia de Requisitos, Testes e Qualidade. Auditoria de 30/11/2026; código na branch feat/conformidade-academica-chat, derivada da main 47b3306. Não se declara certificação ISO/IEC 25010.

Problema: relatos comunitários dispersos dificultam organizar e acompanhar demandas. Objetivo: registrar, validar, persistir e consultar relatos no dispositivo, com retorno claro ao cidadão.

| Integrante | Papel confirmado pelo solicitante |
|---|---|
| Yuri de Lima Gomes | Testes, documentação e design |
| Jefferson Yuri da Silva Ferreira | Design |
| Matheus Vinícius Niris do Nascimento | Testes e documentação |
| Raphael Gutemberg da Silva Santos | Banco de dados e IA |

## Produto e módulos funcionais

| Módulo | Entrega real |
|---|---|
| Perfil local | Cadastro validado, persistência de nome/e-mail, Home/Perfil |
| Registro | Formulário, campos obrigatórios, UUID local, confirmação e feedback |
| Consulta/acompanhamento | Busca, filtros, detalhes, cancelamento e retenção de 24h |

Há um módulo Gradle app e três módulos funcionais; não se usam login fictício ou backend inexistente para inflar essa contagem. Android/Kotlin, Compose/Material 3, ViewModels, Use Cases, Repository, Coroutines/Flow, Room 4 e WorkManager. Ícone/splash e design existentes preservados.

## Elicitação aplicada e limites

Técnicas: (1) modelagem de duas personas hipotéticas, Ana e Carlos, com objetivos rastreados; (2) benchmarking documental de orientações públicas oficiais do Fala.BR e SP156, consultadas nesta auditoria. Foram observadas organização do relato, revisão/confirmar e consulta posterior; a aplicação desses conceitos ao MVP é inferência de projeto.

Método/fontes em docs/elicitation/analise_documental.md. As personas não são participantes reais. Questionário, protocolo e modelos de resposta continuam preparados e vazios: **não houve coleta com usuários reais**.

Fonte acadêmica: Descritivo do Projeto Integrado: Requisitos, Testes e Qualidade, versão 2 fornecida pelo solicitante, três páginas conferidas. O chat com IA é pedido adicional do solicitante; o PDF exige uso de IA na qualidade, não backend ou IA dentro do aplicativo.

Repositório: [YuriHr3/Ajuda_Cidadao](https://github.com/YuriHr3/Ajuda_Cidadao).

<!-- page -->

# 2. Requisitos, MoSCoW e regras

Catálogo completo em docs/requisitos.md. Must/Should/Could delimitam prioridade; Won't indica ausência assumida no MVP, sem contá-la como recurso pronto.

| ID | Requisito | MoSCoW | Estado |
|---|---|---|---|
| RF-01 | Validar entrada demonstrativa | Must | Implementado; não autentica |
| RF-02 | Registrar relato, categoria e local opcional | Must | Implementado |
| RF-03 | Impedir título/descrição em branco | Must | Implementado |
| RF-04 | Persistir demandas no Room | Must | Implementado |
| RF-05 | Listar por criação decrescente | Must | Implementado |
| RF-06 | Buscar por título | Should | Implementado |
| RF-07 | Combinar categoria e status | Should | Implementado |
| RF-08 | Consultar detalhes | Should | Implementado |
| RF-09 | Cancelar demanda ativa com confirmação | Could | Implementado |
| RF-10 | Persistir perfil local de cidadão | Could | Implementado; não é conta online |
| RF-11 | Orientar redefinição demonstrativa | Could | Não envia e-mail nem altera senha |
| RF-12 | Sincronização remota | Won't | Não implementado |
| RF-13 | Coleta por chat com IA real | Could, extensão | Cliente/contrato prontos; serviço ausente |
| RF-14 | Revisar/corrigir e confirmar proposta | Must no chat | Implementado; serviço de teste explícito |
| RF-15 | Limpar Canceladas/Recusadas após 24h | Must | Implementado; execução pode atrasar |

## Regras de negócio rastreáveis

RN-01: título/descrição não brancos. RN-02: local vazio vira null. RN-03: nova demanda Recebida/Média. RN-04: UUID local único, sem protocolo oficial. RN-05: ordem decrescente. RN-06: filtros combinados.

RN-07: informar falha e impedir registro duplicado por toque durante persistência pendente. RN-08: cancelar só Recebida/Em análise/Em andamento, mediante confirmação. RN-09: um perfil local válido por instalação; preservar cadastro existente.

RN-10: retenção vinculada ao estado atual e sua data; transição reinicia, mesma situação não renova; outros estados preservados. RN-11: assistente nunca persiste; usuário confirma no formulário revisado. RN-12: não fabricar categoria, local ou protocolo; validar enum não comprova ausência de alucinações.

Para Canceladas/Recusadas legadas sem data, inicia-se janela completa na primeira observação. Tempo desligado e trecho sem checkpoint após reboot não são creditados por cautela; isso pode atrasar a exclusão. Não se usa data de criação como data de cancelamento.

<!-- page -->

# 3. RNF e matriz de qualidade

Metas e resultados são separados. As características seguem as prioridades do enunciado; esta matriz é avaliação limitada, não conformidade formal com a ISO.

| ID / característica | Meta mensurável | Verificação | Resultado/limite |
|---|---|---|---|
| RNF-01 / Desempenho | Lista 100 em <=2s; consulta SQL <=2s | UI cronometrada e JMeter | SQL p95=10ms; UI não cronometrada |
| RNF-02 / Manutenibilidade | >=70% linhas centrais | JaCoCo e gate | 93,05%, 241/259 |
| RNF-03 / Confiabilidade | Zero erros em testes/lint/build | Gradle e instrumentação | 60 unitários/23 instrumentados; zero falhas locais |
| RNF-04 / Usabilidade | Brancos bloqueados e feedback <=1s | Validações e UI | Comportamento aprovado; 1s não medido |
| RNF-05 / Confiabilidade | Dados mantidos após fechar/reabrir | Arquivo Room e E2E | Perfil/demanda e cancelamento persistidos |
| RNF-06 / Segurança | Zero CVEs críticas sem aceite documentado | Scanner de dependências | Não comprovado: atualização NVD falhou |
| RNF-07 / Segurança | HTTPS, zero chaves de provedor no APK, resposta <=64KiB | Código/contrato e inspeção | Controles implementados; endpoint real ausente |
| RNF-08 / Robustez | Chat até 20 mensagens e 4000 caracteres | BVA/EP unitário | Limites válidos/inválidos aprovados |

## Segurança

Login permanece demonstrativo; não valida identidade ou propriedade dos registros. Room não tem criptografia de aplicação; armazenamento é local e backup está desabilitado. INTERNET foi declarada para o cliente preparado, com cleartext desabilitado. Não se adicionou autenticação fictícia.

Cliente usa certificados padrão, não segue redirects e aplica timeouts 10s/15s. Somente mensagens consentidas são enviáveis; dados do perfil/Room não são anexados automaticamente. Backend futuro precisa autenticação real, limitação de uso, segredo do provedor no servidor e política de privacidade/retenção.

## Usabilidade e confiabilidade

Componentes, paleta verde/creme e navegação foram preservados. Aviso de serviço ausente não bloqueia cadastro manual. Proposta passa por revisão editável e confirmação. E2E valida dados no Room antes/depois da ação; falhas preservam texto ou liberam retry sem sucesso fictício.

Medições anteriores de contraste e fonte 130% permanecem históricas. Não houve novo teste manual com TalkBack, participantes ou todos os dispositivos. Em erro de listagem, o ViewModel atual retorna vazio; diferenciar falha de vazio é melhoria futura de UX, sem alegar cobertura total de tratamento de erros.

<!-- page -->

# 4. Histórias e cenários BDD

Seis histórias completas em docs/historias_usuario.md; arquivos Gherkin em docs/features/. São especificações ligadas a testes JUnit/Compose, sem runner Cucumber executado.

## US-01 - Registrar

Como cidadão, quero registrar um relato para consultá-lo depois. Aceite: campos válidos, estado inicial correto, confirmação e um envio por pendência.

Dado título/descrição válidos e categoria real; Quando confirmo Registrar demanda; Então persiste Recebida/Média e abre a lista. Dados em branco impedem cadastro.

## US-02 - Localizar e acompanhar

Como cidadão, quero pesquisar e filtrar para encontrar meus registros. Aceite: busca por título, categoria/status combinados, detalhes e retorno.

Dado registros persistidos de diferentes categorias; Quando combino busca e filtros; Então aparecem somente os correspondentes e posso abrir os detalhes reais.

## US-03 - Perfil local

Como cidadão, quero salvar identificação local para vê-la na Home/Perfil. Aceite: nome/e-mail válidos, unicidade e preservação após reabertura.

Dado instalação sem perfil; Quando salvo nome/e-mail válidos e reabro o banco; Então os dados permanecem e um novo cadastro não sobrescreve o anterior.

## US-04 - Cancelar

Como cidadão, quero confirmar o cancelamento de uma demanda ativa. Aceite: estados ativos, diálogo e data persistida, sem exclusão imediata.

Dado uma demanda Recebida; Quando dispenso o diálogo; Então nada muda. Quando confirmo; Então fica Cancelada e consultável antes do vencimento.

## US-05 - Retenção

Como responsável pelos dados locais, quero limitar a retenção de Canceladas/Recusadas. Aceite: 24h verificáveis, idempotência e demais estados preservados.

Dado Cancelada/Recusada há 86.399.999 ms verificáveis; Quando limpo; Então mantenho. Aos 86.400.000 ms ou mais, excluo se relógio/checkpoints permitirem; outros estados permanecem.

## US-06 - Assistência revisável

Como cidadão, quero revisar um relato organizado antes de registrar. Aceite: consentimento, esclarecimento de faltas, correção, clique final e fallback manual.

Dado serviço configurado retorna proposta; Quando reviso/corrijo; Então ainda não há registro. Somente ao confirmar persisto. Sem serviço, informo indisponibilidade e mantenho formulário.

US-06 foi automatizada com serviço controlado e Room real. Não comprova funcionamento de modelo de IA, ainda ausente.

<!-- page -->

# 5. Testes, EP/BVA e cobertura

| Nível | Quantidade local | Evidência |
|---|---|---|
| Unitários | 60 aprovados; 0 falhas/erros/ignorados | XMLs JUnit e métricas |
| Instrumentados | 23 aprovados; 0 falhas | Runner Android 17/API37 |
| E2E com Room | 2, incluídos nos 23 | Perfil/registro/consulta/cancelar/reabertura; revisão do chat |
| UI/contrato | Incluídos nos 23, não somados novamente | Fakes declarados para isolar serviço/interface |

O teste aritmético do template foi removido por não testar o produto. Não houve skip/ignore ou assertion vazia para passar no CI. Transações/migrações usam Room real; fakes unitários não substituem sua prova de integração.

| CT / regra | EP e BVA aplicados | Oráculo real |
|---|---|---|
| CT-02 / campos | Vazio, espaços,1 caractere e válidos | Não gravar inválido; persistir válido |
| CT-03 / duplicidade | Envio pendente versus retry após falha | Um callback pendente, segundo só após liberar |
| CT-04 / consulta | Correspondência/ausência e filtros combinados | Conteúdo da lista/detalhes |
| CT-06 / perfil | Nome 0/1/brancos; e-mail válido/inválido | Perfil preservado e sem sobrescrita |
| CT-08 / retenção | 24h-1ms, 24h, 24h+1ms; dois estados e demais | Registro mantido/excluído no banco |
| CT-09 / chat | 1/4000/4001 caracteres;20/21 mensagens | Rejeitar antes do serviço; preservar texto |
| CT-10 / confirmação | Proposta/revisão versus clique final | Zero registros até confirmar |

## Cobertura mensurada

**Central: 241/259 linhas = 93,05%. Global: 267/1568 = 17,03%.** Os denominadores são distintos; não se afirma 70% global.

Central inclui Domain/model/use cases, implementações de Repository, todos os ViewModels/factories e helpers autorais de DemandaDao. Exclui implementações Room geradas. Global inclui UI/tema e Room gerado; exclui R, BuildConfig e testes. Infraestrutura de rede/Worker não é apresentada como serviço central unitário.

Gate checkCoreCoverage exige 70% e dados/classes não vazios. Os XMLs e o badge local são extraídos por docs/registrar_metricas.py. Medição histórica 94,68%/11,32% tinha outros denominadores e não é substituída retroativamente.

Rastreabilidade completa: docs/rastreabilidade.md, CT-01 a CT-10, CT-NF-01 e CT-Q-01 a CT-Q-03.

<!-- page -->

# 6. Não funcional, métricas e uso de IA

## JMeter: execução real da alternativa de carga

JMeter 5.6.3 e SQLite JDBC 3.54.1.0. Fixture descartável de 100 demandas construída do schema Room 4 exportado; nenhuma cópia de dados de cidadão. 10 threads, 20 repetições, SQL idêntico ao DAO de listagem.

| Métrica | Resultado |
|---|---|
| Amostras / falhas | 200 /0 |
| p95 / máximo | 10ms /253ms |
| Throughput calculado do JTL | 200 consultas/s no intervalo amostrado |
| Assertions | 100 linhas, criação decrescente e consulta <=2s |

É carga SQL/JDBC desktop, não renderização Android, Room/Coroutines, backend ou IA. Scripts recusam sobrescrever banco existente/usar arquivo fora de build; relatório vazio é erro. Plano JMX e análise em tests/non-functional; JTL/resumo em docs/evidencias/carga.

## Segurança: tentativa não concluída

OWASP Dependency-Check 13.0.0 foi baixado; a atualização NVD falhou com saída 8, por chave inválida/ausente. **Não houve scan concluído, lista de CVEs ou conclusão de ausência de vulnerabilidades.** Log preservado. O requisito não funcional do PDF admite carga OU segurança; é atendido pelo JMeter, não pela falha do scanner.

## Análise estática e densidade observada

Lint: 0 erros e 18 avisos não bloqueantes; não se declara ausência de problemas só por passar no lint. D-01: envio duplicável durante callback de persistência, corrigido com bloqueio e teste de regressão.

Registro restrito: 1 defeito observado/2,336 KLOC físicas Kotlin = 0,428/KLOC, incluindo imports/comentários. Não há inventário histórico completo nem estimativa de defeitos desconhecidos. Contagem/metodologia reproduzíveis em metricas.json.

## IA como apoio à qualidade

Codex auxiliou leitura do PDF, catálogo/rastreabilidade, casos de borda, fixtures e inspeção. Exemplos verificáveis: limites de chat, proteção contra resposta atrasada, E2E com Room e seletor de popup corrigido após falha. Métricas vêm de execuções, não de estimativas da IA.

O primeiro teste E2E falhou por seletor ambíguo e foi reexecutado. O primeiro CI API35 revelou elemento abaixo da dobra; teste passou a rolar e usar navegação fixa, mantendo assertions. Revisão/aprovação pelos integrantes e arguição permanecem humanas. Registro completo: docs/uso_ia_qualidade.md.

<!-- page -->

# 7. CI, arquitetura e rastreabilidade

## Pipeline real

Workflow .github/workflows/ci.yml: push em todas as branches, pull_request para main e disparo manual. Job Test and Build executa testes, lint, APK, compilação dos instrumentados, relatórios e gate central. Job Room and UI E2E usa emulador API35 e executa connectedDebugAndroidTest. Artefatos de relatório são preservados mesmo em falha; não se desabilitam verificações.

Main 47b3306 tinha run 46511340575 aprovado. A primeira execução da extensão, run 46517783216, aprovou build/unitários e falhou em uma assertion de visibilidade no emulador menor. A correção preservou as assertions. A reexecução no commit 7e11990 aprovou os dois jobs e os 23 instrumentados no Android 15/API35: [run 46519655778](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46519655778).

## Arquitetura e banco preservados

Compose -> ViewModels -> Use Cases/interfaces -> Repositories -> DAO/Room 4. WorkManager executa retenção persistente. Cliente conversacional é adaptador de serviço, separado do Repository e sem permissão lógica para registrar automaticamente.

Esta tarefa apenas exportou o schema; não adicionou colunas ou migrações. Mantém demandas/cidadão e migrações 1→2,2→3,3→4. Testes exercitam cadeia 2→4,3→4 e reabertura, sem alegar nova execução de instalação versão 1. Diagrama: docs/arquitetura.md.

## Do requisito à evidência

| Requisitos/histórias | Automação principal | Evidência |
|---|---|---|
| RF-02/03/04, US-01 | Validação/registro, formulário e E2E Room | JUnit + instrumentação |
| RF-05/06/07/08, US-02 | Repository/DAO + busca/filtros/detalhes E2E | Room e UI reais |
| RF-10, US-03 | Cadastro/Repository/VM e reabertura | Perfil persistido |
| RF-09, US-04 | Caso de uso, SQL e confirmação E2E | Estado/data reais |
| RF-15, US-05 | Política, DAO e Worker | Limites 24h/repetição |
| RF-13/14, US-06 | Domínio/VM/contrato e revisão com Room | Serviço de teste; online pendente |

Estrutura adaptada: app/src/main para código; app/src/test para unitários; app/src/androidTest para integração/E2E; índices tests/unit e tests/integration; carga em tests/non-functional; docs e PDF técnico. Não se moveram fontes Android para uma estrutura artificial.

[Repositório público e Actions](https://github.com/YuriHr3/Ajuda_Cidadao/actions). Sem merge automático nesta execução.

<!-- page -->

# 8. Fechamento e pendências explícitas

| Exigência do enunciado | Estado auditado | Evidência/limite |
|---|---|---|
| Aplicação funcional + 3 módulos + banco | CONCLUÍDO | Perfil, registro e acompanhamento; Room real |
| 10 RF, 5 RNF e MoSCoW | CONCLUÍDO | 15 RF e 8 RNF; recursos planejados identificados |
| Duas técnicas de elicitação | CONCLUÍDO | Personas hipotéticas + benchmarking; sem participantes |
| Cinco histórias/aceite/Gherkin | CONCLUÍDO | Seis histórias e arquivos .feature |
| Matriz de qualidade mensurável | CONCLUÍDO | Metas/resultado separados; não certifica ISO |
| Unitários/integração/E2E | CONCLUÍDO | 60 unitários,23 instrumentados; sem skips |
| EP/BVA aplicado | CONCLUÍDO | Texto, chat, estados e 24h |
| >=70% linhas centrais | CONCLUÍDO | 93,05%; global 17,03% distinto |
| Linter/métricas/densidade | CONCLUÍDO | Lint e registro restrito, sem histórico completo |
| Teste não funcional | CONCLUÍDO | JMeter real; scanner NVD não concluído |
| Pipeline ativa e verde | CONCLUÍDO | Run 46519655778: dois jobs aprovados |
| IA na qualidade | CONCLUÍDO | Registro de atividades e exemplos verificáveis |
| Papéis por integrante | CONCLUÍDO | Informados pelo solicitante, sem inventar contribuições |
| README, estrutura e PDF <=8 páginas | CONCLUÍDO | Fonte única e renderização revisada |
| Demonstração/arguição presencial | NÃO VERIFICADO | Dependem de equipe/banca |

## O que ainda exige ação humana ou infraestrutura

- Revisar/aprovar as alterações e decidir o merge; nenhum merge automático.
- Preparar demonstração presencial e respostas individuais, usando roteiro/perguntas existentes.
- Disponibilizar proxy/provedor de IA e autenticação real do serviço para concluir RF-13; segredo somente no servidor. IA real não está funcionando.
- Validar categorização, esclarecimentos, ausência de dados inventados e privacidade com modelo real antes de anunciar esse recurso.
- Aplicar coleta consentida se desejada/exigida pela banca; não há participantes/respostas reais. Personas continuam hipóteses.
- Obter acesso NVD/Snyk para um scan de dependências se a meta RNF-06 for exigida; hoje não há comprovação de zero CVEs críticas.
- Medir tempo de UI, testar TalkBack/teclado/outros aparelhos conforme metas ainda não verificadas.

## Entrega honesta

O MVP local e as automações têm evidências verificáveis. Não se anuncia autenticação, backend, sincronização, recuperação real de senha, protocolo oficial, IA conectada, segurança garantida, cobertura 70% global ou coleta empírica inexistentes.

Fontes detalhadas: docs/requisitos.md, historias_usuario.md, rastreabilidade.md, estrategia_testes.md, ia-conversacional.md, uso_ia_qualidade.md e docs/evidencias/. O PDF contém oito seções/páginas; dados e limites devem permanecer coerentes com os artefatos.
