````
# Ajuda Cidadão

**Aplicativo Android para registrar, organizar e acompanhar demandas da comunidade.**

[![Android 26+](https://img.shields.io/badge/Android-26%2B-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)
[![CI da main](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml)
[![Cobertura central local](docs/evidencias/auditoria/cobertura-central.svg)](docs/evidencias/auditoria/metricas.json)

[Funcionalidades](#funcionalidades) · [Executar](#como-executar) · [Testes](#testes-e-qualidade) · [CI](#cicd) · [Documentação](#documentação) · [Contribuição](#contribuição)

## Proposta

Manifestações sobre problemas urbanos, necessidades e sugestões podem ficar dispersas, dificultando sua organização e consulta. O Ajuda Cidadão oferece um fluxo para registrar relatos, armazená-los localmente e sincronizá-los com o Firestore, permitindo acompanhar seus estados.

O projeto é um MVP acadêmico. **Na interface e no launcher, o aplicativo utiliza a identidade Voz Cidadã**; o nome do projeto Gradle é Ajuda Cidadão e o repositório é Ajuda_Cidadao. Há autenticação real com Firebase Authentication e persistência/sincronização remota de demandas com Cloud Firestore. O aplicativo, porém, não envia manifestações automaticamente a órgãos públicos.

Este README considera as implementações de `feat/conformidade-academica-chat`, integradas pela [PR #24](https://github.com/YuriHr3/Ajuda_Cidadao/pull/24), as alterações recentes de integração Firebase e as evidências de 30/11/2026. Os resultados de testes anteriores à integração Firebase estão identificados como históricos.

## Funcionalidades

Existem três módulos funcionais em um único módulo Gradle (`:app`):

| Módulo | Funcionalidades implementadas |
|---|---|
| Conta e perfil | Cadastro e login com Firebase Authentication; conta vinculada à identidade Firebase. Os dados e demandas devem respeitar o UID autenticado. |
| Registro de demandas | **Formulário tradicional disponível**, com título, descrição, categoria e localização opcional; validação, feedback e bloqueio de novo envio enquanto a persistência está pendente. |
| Consulta e acompanhamento | Listagem, busca por título, filtros de categoria/status, detalhes, cancelamento com confirmação e limpeza persistente de registros expirados. |

Também estão implementados Home, navegação entre telas, fluxo de autenticação Firebase, ícone adaptativo e SplashScreen AndroidX sem atraso artificial. O cadastro e o login foram testados no emulador com Firebase Authentication. A redefinição de senha depende da configuração e validação do fluxo no Firebase. Sair deve encerrar a sessão autenticada; a persistência de demandas não deve permitir acesso cruzado entre usuários.

**Cancelamento e retenção:** demandas Recebidas, Em análise ou Em andamento podem ser canceladas nos detalhes, após confirmação. Resolvidas, Recusadas e Canceladas não permitem novo cancelamento. Cancelar não apaga imediatamente o registro e não possui desfazer. Os seis estados podem ser consultados/filtrados. Somente Canceladas e Recusadas são excluídas definitivamente após 24 horas verificadas, por WorkManager e limpeza antes das consultas; restrições do Android e proteção contra alterações do relógio/reboot podem atrasar a exclusão. [Regras e limites](docs/evidencias/retencao-demandas.md).

### Integração conversacional preparada

Há interface, ViewModel, contrato e cliente HTTPS preparados para um assistente. **A IA real ainda não está conectada: não existe backend/provedor disponível.** Sem configuração, o aplicativo informa a indisponibilidade e mantém o cadastro manual.

O fluxo preparado solicita consentimento, recebe um rascunho, permite revisão/correção e só registra após a confirmação do usuário no formulário. A conversa não grava demandas automaticamente. Os testes usam serviço controlado, identificado como teste; não são evidência de conversa com um modelo real.

A configuração futura aceita uma URL pública HTTPS pela propriedade Gradle `vozCidada.aiProxyUrl`, vazia por padrão. Segredos do provedor devem permanecer no servidor; autenticação do proxy, limites de uso e privacidade precisam ser definidos antes de habilitá-lo. [Contrato, arquitetura e pendências](docs/ia-conversacional.md).

## Interface

Jetpack Compose/Material 3, componentes compartilhados e identidade verde/creme do Voz Cidadã. Capturas reais de validações anteriores, com dados de teste; não representam avaliação com usuários:

<img src="docs/evidencias/ui-captures/home.png" width="220" alt="Home do Voz Cidadã" />
<img src="docs/evidencias/ui-captures/listagem.png" width="220" alt="Listagem de demandas no emulador" />
<img src="docs/evidencias/auditoria/nova-demanda-manual.png" width="220" alt="Cadastro manual com aviso de que a IA não está configurada" />

Mais capturas: [UI](docs/evidencias/ui-captures/), [cadastro/cancelamento](docs/evidencias/cadastro-cancelamento/) e [ícone/splash](docs/evidencias/app-icon-splash.md).

## Tecnologias utilizadas

| Tecnologia/ferramenta | Uso real |
|---|---|
| Kotlin; Android SDK | Código do aplicativo; mínimo API 26, target 36, compile SDK 37.1 |
| Jetpack Compose; Material 3 | Interface declarativa, tema e componentes |
| AndroidX ViewModel; Coroutines/Flow | Estado de apresentação e operações assíncronas |
| Room 2.8.5; SQLite; KSP | Entidades, DAO, persistência e geração de código |
| WorkManager 2.12.0 | Limpeza de demandas expiradas e tarefas de sincronização em segundo plano conforme implementação |
| Firebase Authentication | Cadastro e autenticação de usuários |
| Cloud Firestore | Persistência remota de demandas organizadas por usuário |
| AndroidX Core SplashScreen | Inicialização integrada ao tema Android |
| HttpsURLConnection; org.json | Cliente e contrato da integração conversacional preparada |
| Gradle Wrapper 9.4.1; AGP 9.2.1 | Build e tarefas Android |
| JUnit 4; kotlinx-coroutines-test | Testes unitários e de coroutines |
| AndroidX Test; Compose UI Test; Espresso | Testes instrumentados, UI e integração |
| JaCoCo 0.8.14 | Cobertura e verificação do limite central |
| JMeter 5.6.3; SQLite JDBC | Carga SQL desktop, fora das dependências do app |
| Python; ReportLab; pypdf | Extração de métricas e geração do relatório PDF |
| Git; GitHub Actions | Versionamento e integração contínua |

Dependências e versões: [catálogo Gradle](gradle/libs.versions.toml), [configuração do app](app/build.gradle.kts) e [Wrapper](gradle/wrapper/gradle-wrapper.properties).

## Arquitetura

O aplicativo segue MVVM com casos de uso e Repository Pattern:

`Compose → ViewModel → Use Cases/contratos de domínio → Repository → fontes locais/remotas (Room/Firebase)`

- **UI:** telas, componentes, tema e ViewModels; a MainActivity coordena a navegação por estado.
- **Domain:** modelos, regras, casos de uso e interfaces de repositório/assistente.
- **Data:** implementações dos repositórios, entidades/DAO, integração Firebase, cliente HTTPS e Workers.

O assistente é separado da persistência. A confirmação reutiliza o cadastro existente. O banco local Room está na **versão de schema 4**, com migrações 1→2, 2→3 e 3→4; isso não é a versão da biblioteca Room. A persistência remota utiliza Firebase/Firestore e deve manter os dados isolados pelo UID autenticado.

[Diagrama e organização das camadas](docs/arquitetura.md). Fontes em `app/src/main/`, unitários em `app/src/test/`, instrumentados em `app/src/androidTest/` e carga em `tests/non-functional/`.

## Como executar

### Pré-requisitos

- Android Studio compatível com o AGP configurado no projeto.
- Android SDK 37.1 e componentes solicitados pela sincronização Gradle.
- JDK 21 para o daemon Gradle, conforme [gradle-daemon-jvm.properties](gradle/gradle-daemon-jvm.properties). A CI inicia com JDK 17 e utiliza o provisionamento do daemon definido no projeto.
- Emulador ou dispositivo com Android 8.0/API 26 ou superior.
- Acesso à internet para baixar SDK, Gradle e dependências na primeira execução e para os serviços Firebase.

### Configuração Firebase

O aplicativo usa Firebase Authentication e Cloud Firestore. Para executar a integração, configure um projeto Firebase e o aplicativo Android correspondente, habilite o método de autenticação utilizado e configure o Firestore com regras de segurança que restrinjam o acesso ao UID autenticado. Disponibilize localmente os parâmetros e o arquivo de configuração Firebase exigidos pelo build (como `google-services.json`, caso aplicável). Revise regras e configuração antes de publicar; não coloque credenciais privadas ou dados sensíveis no repositório.

### Abrir e executar

```bash
git clone https://github.com/YuriHr3/Ajuda_Cidadao.git
cd Ajuda_Cidadao
```

1. Abra a pasta clonada no Android Studio.
2. Configure o Gradle JDK e aguarde a sincronização; instale os componentes do SDK solicitados.
3. Confira a configuração Firebase local e suas regras de acesso.
4. Inicie um emulador ou conecte um dispositivo com depuração USB habilitada.
5. Selecione a configuração `app` e execute **Run**.

A integração Firebase precisa estar configurada para cadastro e login reais. O registro e o login com Firebase Authentication, a criação de uma demanda e a persistência no Firestore foram testados manualmente no emulador. A integração conversacional continua sem backend/provedor real e não é necessária para registrar demandas manualmente.

Build pelo terminal: `./gradlew assembleDebug` (Windows: `.\gradlew.bat assembleDebug`). APK gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Testes e qualidade

Resultados registrados em 30/11/2026 para a entrega da PR #24: código `7e11990` e consolidação documental `91bccad`. São medições existentes, não uma nova execução a cada edição do README. **Esses números são históricos, anteriores às mudanças Firebase, e não medem a cobertura da integração remota.**

| Verificação | Resultado comprovado |
|---|---|
| Unitários | **60 aprovados**, zero falhas/erros/ignorados |
| Instrumentados locais — Android 17/API 37 | **23 aprovados**, incluindo dois E2E com Room de arquivo real |
| Instrumentados na CI da PR #24 — Android 15/API 35 | **23 aprovados** |
| Lint | Zero erros e 18 avisos não bloqueantes |
| APK Debug e APK de testes | Builds aprovados |
| Cobertura central de linhas | **93,05% — 241/259** |
| Cobertura global de linhas | **17,03% — 267/1568** |
| Gate `checkCoreCoverage` | Aprovado; mínimo de 70% central |
| Carga JMeter | 200 consultas, zero erros, p95 de 10 ms |

O escopo central inclui modelos/casos de uso, implementações de Repository, todos os ViewModels e helpers autorais de DemandaDao, excluindo implementações geradas pelo Room. A cobertura global inclui também UI/tema e código gerado. **93,05% central não significa 93,05% do aplicativo inteiro.** Os [XMLs JaCoCo](docs/evidencias/auditoria/) e [contadores consolidados](docs/evidencias/auditoria/metricas.json) comprovam ambos os percentuais; o badge central é local e datado.

Os testes documentados para a PR #24 exercitam validações, perfil local, registro, filtros/detalhes, cancelamento, migrações, retenção e limites/erros do chat. Há testes de UI com fakes e dois E2E com camadas reais até um banco Room isolado. Esses testes e percentuais são anteriores à integração Firebase e não comprovam testes automatizados de regras, isolamento por UID ou sincronização remota. O JMeter mede SQLite/JDBC no desktop, **não** latência da UI Android, backend ou IA. [Método e reprodução da carga](tests/non-functional/README.md).

### Executar testes e cobertura

Na raiz do projeto, Linux/macOS:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage
./gradlew connectedDebugAndroidTest
```

Windows/PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
.\gradlew.bat jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage
.\gradlew.bat connectedDebugAndroidTest
```

A última tarefa requer emulador/dispositivo conectado. `assembleDebugAndroidTest` apenas compila o APK de testes; não executa os instrumentados.

Relatórios locais: `app/build/reports/tests/testDebugUnitTest/`, `app/build/reports/lint-results-debug.html` e `app/build/reports/jacoco/`. O gate exige pelo menos 70% central e dados/classes não vazios. [Estratégia e limites](docs/estrategia_testes.md) · [Instrumentação local registrada](docs/evidencias/auditoria/instrumentacao.txt) · [Qualidade](docs/qualidade.md).

### Validações manuais recentes da integração Firebase

Durante a integração, foram relatados os seguintes resultados:

- `.\gradlew.bat test` — BUILD SUCCESSFUL.
- `.\gradlew.bat lint` — BUILD SUCCESSFUL.
- `.\gradlew.bat assembleDebug` — BUILD SUCCESSFUL.
- Cadastro e login reais testados no emulador com Firebase Authentication.
- Criação de demanda e verificação do documento no Firestore.
- Reabertura do aplicativo e confirmação da persistência da demanda.

Essas verificações foram relatadas pelo desenvolvedor; não constituem auditoria independente nem comprovam testes automatizados de regras, isolamento entre usuários ou todos os cenários de sincronização.

## CI/CD

O [workflow Android CI](.github/workflows/ci.yml) dispara em **push de qualquer branch**, **pull request para main** e **execução manual**:

1. **Test and Build:** unitários, lint, APKs, relatórios JaCoCo e gate central.
2. **Room and UI E2E:** testes instrumentados em emulador Android 15/API 35.

Os relatórios e o APK Debug são preservados como artefatos. Há integração contínua; **não há deploy/CD, publicação na Play Store ou distribuição de release automatizados**.

**Estado remoto verificado em 30/11/2026:** a [execução da PR #24](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46522135936), commit `91bccad`, aprovou os dois jobs. Após o merge, a [execução da main](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46523388472), commit `351a68f`, aprovou Test and Build e **falhou em Room and UI E2E**, com `RootViewWithoutFocusException` do Espresso. Essa falha permanece pendente de diagnóstico; não é apresentada como pipeline totalmente verde. O badge no topo acompanha a main.

[Documentação da configuração e execuções anteriores](docs/evidencias/ci-cd.md).

## Documentação

| Documento | Conteúdo |
|---|---|
| [Requisitos](docs/requisitos.md) | Escopo, RF/RNF, regras, personas e MoSCoW |
| [Histórias de usuário](docs/historias_usuario.md) | Histórias e critérios de aceitação |
| [BDD — demandas](docs/features/demandas.feature) / [chat](docs/features/chat.feature) | Especificações Gherkin; sem runner Cucumber executado |
| [Rastreabilidade](docs/rastreabilidade.md) | Requisitos, EP/BVA, implementação, testes e evidências |
| [Arquitetura](docs/arquitetura.md) | Camadas, diagrama e organização Android |
| [Estratégia de testes](docs/estrategia_testes.md) | Pirâmide, métricas, comandos e limitações |
| [Qualidade](docs/qualidade.md) / [PDF de oito páginas](docs/relatorio-qualidade-voz-cidada.pdf) | Metas, resultados e pendências |
| [Evidências](docs/evidencias/README.md) | Índice de capturas, logs, cobertura, carga e CI |
| [Conformidade acadêmica](docs/conformidade-academica.md) | Matriz e relatório A–J da entrega da PR #24 |
| [Roteiro de demonstração](docs/roteiro_demo.md) | Sequência demonstrável do MVP |
| [Perguntas de defesa](docs/perguntas_defesa.md) | Respostas fundamentadas na implementação |
| [Elicitação](docs/elicitation/) | Análise documental, instrumentos e modelos; sem coleta real |
| [Integração conversacional](docs/ia-conversacional.md) | Contrato preparado e infraestrutura pendente |
| [Uso de IA na qualidade](docs/uso_ia_qualidade.md) | Apoio realizado e limites |
| [Equipe](docs/equipe.md) | Papéis confirmados |

Os documentos preservam resultados e limites das respectivas verificações; a situação mais recente da CI está destacada acima. A avaliação de qualidade não constitui certificação ISO/IEC 25010, de segurança ou de acessibilidade.

## Equipe

| Integrante | Responsabilidade confirmada |
|---|---|
| Yuri de Lima Gomes | Testes, documentação e design |
| Jefferson Yuri da Silva Ferreira | Design |
| Matheus Vinícius Niris do Nascimento | Testes e documentação |
| Raphael Gutemberg da Silva Santos | Banco de dados e IA |

[Atribuições e contexto da equipe](docs/equipe.md).

## Limitações e pendências

- **IA conversacional:** sem backend/provedor real; cliente e fluxo preparados. Autenticação do proxy, limites de uso e privacidade ainda precisam ser disponibilizados e validados.
- **Segurança:** varredura de vulnerabilidades não concluída; a atualização NVD do OWASP Dependency-Check falhou. Não há comprovação de ausência de CVEs.
- **Acessibilidade:** teste manual com TalkBack pendente; verificações básicas anteriores não equivalem a acessibilidade integral.
- **Desempenho:** medição de latência da UI/feedback pendente; o resultado JMeter refere-se apenas a SQL desktop.
- **Usuários:** questionário/protocolo preparados, personas hipotéticas e benchmarking documental registrados, mas **sem coleta real com usuários**.
- **CI:** falha de foco na instrumentação da main após o merge da PR #24, conforme execução referenciada acima.
- **Firebase e segurança:** cadastro/login e persistência Firestore foram testados manualmente; ainda é necessário documentar e automatizar a auditoria das regras, isolamento por UID, cenários de sincronização offline/online, falhas e retentativas. Não assumir que esses cenários estão validados apenas pelos testes manuais.
- **Dados locais:** Room sem criptografia de aplicação; backup automático desabilitado. Usar dados de teste.
- **Escopo:** sem painel administrativo, envio oficial, notificações, mapa, indicadores, edição de demandas ou exclusão manual. A recusa administrativa não possui tela; registros já Recusados seguem a regra de retenção. O ID é um UUID local, não protocolo oficial.
- **Build:** aviso conhecido de AGP 9.2.1 testado até compile SDK 37.0, enquanto o projeto usa 37.1.

## Contribuição

1. Parta da main atualizada e crie uma branch específica (`feat/`, `fix/`, `docs/` ou `qa/`), preservando alterações locais.
2. Mantenha mudanças focadas, reutilizando arquitetura, regras e design system.
3. Para alterações de código, execute unitários, lint, build e testes instrumentados pertinentes; confira `git diff --check`. Em documentação, valide os links e as afirmações.
4. Abra uma pull request para `main`, descrevendo mudanças, validações e limitações. Aguarde revisão; não faça merge automático.

Não versione credenciais, dados pessoais ou configurações locais. Não apresente fixtures, testes controlados ou funcionalidades planejadas como serviços reais.

## Licença

Projeto desenvolvido para fins acadêmicos. Uma licença formal de distribuição ainda não está especificada.

````