# 🗣️ Voz Cidadã

**Uma plataforma para aproximar a população dos problemas de sua comunidade.**

Aplicativo Android desenvolvido para registrar, organizar e acompanhar demandas comunitárias, facilitando a centralização de manifestações relacionadas a problemas urbanos e necessidades locais.

<p align="center">

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Design-Material%203-6750A4?logo=materialdesign&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26-3DDC84?logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle&logoColor=white)

</p>

<p align="center">

![Firebase](https://img.shields.io/badge/Firebase-Integrated-FFCA28?logo=firebase&logoColor=black)
![Authentication](https://img.shields.io/badge/Auth-Firebase%20Authentication-FFCA28?logo=firebase&logoColor=black)
![Firestore](https://img.shields.io/badge/Database-Cloud%20Firestore-FFCA28?logo=firebase&logoColor=black)
![Room](https://img.shields.io/badge/Local%20Database-Room-4479A1?logo=sqlite&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?logo=sqlite&logoColor=white)
![WorkManager](https://img.shields.io/badge/Background-WorkManager-4285F4)

</p>

<p align="center">

![MVVM](https://img.shields.io/badge/Architecture-MVVM-blue)
![Repository](https://img.shields.io/badge/Pattern-Repository-795548)
![Coroutines](https://img.shields.io/badge/Async-Kotlin%20Coroutines-7F52FF)
![Flow](https://img.shields.io/badge/Reactive-Flow-7F52FF)
![ViewModel](https://img.shields.io/badge/AndroidX-ViewModel-4285F4)

</p>

<p align="center">

![JUnit](https://img.shields.io/badge/Testing-JUnit-25A162?logo=junit5&logoColor=white)
![Espresso](https://img.shields.io/badge/Testing-Espresso-3DDC84)
![Compose UI Test](https://img.shields.io/badge/Testing-Compose%20UI%20Test-4285F4)
![JaCoCo](https://img.shields.io/badge/Coverage-JaCoCo-9B59B6)
![Lint](https://img.shields.io/badge/Quality-Android%20Lint-3DDC84)

</p>

<p align="center">

![Git](https://img.shields.io/badge/Version%20Control-Git-F05032?logo=git&logoColor=white)
![GitHub](https://img.shields.io/badge/Repository-GitHub-181717?logo=github&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-21-ED8B00?logo=openjdk&logoColor=white)
![Android Studio](https://img.shields.io/badge/IDE-Android%20Studio-3DDC84?logo=androidstudio&logoColor=white)

</p>

<p align="center">

![Repository Size](https://img.shields.io/github/repo-size/YuriHr3/Ajuda_Cidadao)
![Last Commit](https://img.shields.io/github/last-commit/YuriHr3/Ajuda_Cidadao)
![Issues](https://img.shields.io/github/issues/YuriHr3/Ajuda_Cidadao)
![Pull Requests](https://img.shields.io/github/issues-pr/YuriHr3/Ajuda_Cidadao)
![CI Main](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml/badge.svg?branch=main)

</p>

---

## 📑 Índice

- [Sobre o projeto](#-sobre-o-projeto)
- [Problemática](#-problemática)
- [Objetivos](#-objetivos)
- [Funcionalidades](#-funcionalidades)
- [Interface](#-interface)
- [Tecnologias](#-tecnologias)
- [Arquitetura](#-arquitetura)
- [Banco de dados](#-banco-de-dados)
- [Integração Firebase](#-integração-firebase)
- [Integração conversacional](#-integração-conversacional)
- [Como executar](#-como-executar)
- [Testes e qualidade](#-testes-e-qualidade)
- [CI/CD](#-cicd)
- [Documentação](#-documentação)
- [Equipe](#-equipe)
- [Limitações e pendências](#-limitações-e-pendências)
- [Contribuição](#-contribuição)
- [Licença](#-licença)

---

## 📌 Sobre o projeto

O **Voz Cidadã** é um aplicativo Android desenvolvido com o objetivo de permitir que cidadãos registrem, organizem e acompanhem demandas relacionadas a problemas e necessidades de sua comunidade.

O projeto busca oferecer um ambiente digital centralizado para manifestações da população, possibilitando o registro e o acompanhamento de demandas por meio de uma interface acessível e organizada.

O aplicativo possui autenticação de usuários, persistência local e integração com Firebase para armazenamento remoto das demandas.

> O Voz Cidadã é um MVP acadêmico. Ele não possui integração oficial com órgãos públicos e não envia automaticamente manifestações a instituições governamentais.

## 🎯 Problemática

Problemas urbanos, necessidades comunitárias e solicitações da população frequentemente são comunicados por canais dispersos, dificultando sua organização, consulta e acompanhamento.

A ausência de centralização pode prejudicar a visibilidade das necessidades da comunidade e dificultar a organização das manifestações.

O Voz Cidadã propõe uma solução digital para centralizar essas manifestações, permitindo que os usuários registrem e acompanhem suas demandas em um único aplicativo.

## 🚀 Objetivos

- Facilitar o registro de manifestações da população.
- Centralizar demandas comunitárias em uma aplicação.
- Permitir a consulta e o acompanhamento dos registros.
- Organizar demandas por categorias e status.
- Proporcionar uma interface simples e intuitiva.
- Utilizar tecnologias modernas de desenvolvimento Android.
- Aplicar princípios de arquitetura, testes e qualidade de software.

---

## ✨ Funcionalidades

### 👤 Conta e perfil

- Cadastro de usuários.
- Login com Firebase Authentication.
- Sessão autenticada.
- Perfil vinculado à identidade Firebase.

### 📝 Registro de demandas

- Cadastro manual de demandas.
- Título e descrição.
- Seleção de categoria.
- Localização opcional.
- Validação de campos.
- Feedback durante o processo de registro.

### 📋 Consulta e acompanhamento

- Listagem de demandas cadastradas.
- Busca por título.
- Filtros por categoria.
- Filtros por status.
- Visualização de detalhes.
- Cancelamento de demandas com confirmação.
- Retenção e limpeza automática de registros expirados.

### 🔄 Persistência e sincronização

- Persistência local utilizando Room.
- Integração remota com Cloud Firestore.
- Organização de demandas vinculadas ao usuário autenticado.
- Infraestrutura de sincronização conforme implementação.

### 💬 Assistente conversacional preparado

- Interface preparada para interação conversacional.
- Estrutura de integração com serviço externo.
- Revisão do conteúdo antes do registro.
- Confirmação explícita antes de cadastrar uma demanda.

> **A integração com uma IA real ainda não está disponível.** O fluxo conversacional está preparado, mas depende da implementação e configuração de um backend e de um provedor de IA.

---

## 📱 Interface

O aplicativo utiliza Jetpack Compose e Material 3, com identidade visual baseada nas cores verde e creme do Voz Cidadã.

### Telas do aplicativo

<p align="center">
  <img src="docs/evidencias/ui-captures/home.png" width="220" alt="Tela inicial do Voz Cidadã"/>
  <img src="docs/evidencias/ui-captures/listagem.png" width="220" alt="Listagem de demandas"/>
  <img src="docs/evidencias/auditoria/nova-demanda-manual.png" width="220" alt="Cadastro manual de demanda"/>
</p>

<sub>Capturas reais do aplicativo em ambiente de testes. Não representam avaliação com usuários.</sub>

Mais capturas e evidências:

- [Capturas da interface](docs/evidencias/ui-captures/)
- [Cadastro e cancelamento](docs/evidencias/cadastro-cancelamento/)
- [Ícone e Splash Screen](docs/evidencias/app-icon-splash.md)

---

## 🛠️ Tecnologias

### Desenvolvimento Android

| Tecnologia | Utilização |
|---|---|
| Kotlin | Linguagem principal |
| Android SDK | Desenvolvimento da aplicação |
| Jetpack Compose | Construção da interface |
| Material 3 | Design system |
| AndroidX ViewModel | Gerenciamento de estado |
| Kotlin Coroutines | Operações assíncronas |
| Flow | Fluxos de dados reativos |
| AndroidX Core SplashScreen | Splash Screen |

### Banco de dados e serviços

| Tecnologia | Utilização |
|---|---|
| Room | Persistência local |
| SQLite | Banco de dados local |
| KSP | Processamento e geração de código |
| Firebase Authentication | Autenticação |
| Cloud Firestore | Persistência remota |
| WorkManager | Tarefas em segundo plano |

### Arquitetura e padrões

| Tecnologia/padrão | Utilização |
|---|---|
| MVVM | Separação entre interface e estado |
| Repository Pattern | Abstração de acesso aos dados |
| Use Cases | Encapsulamento de operações de domínio |
| Coroutines | Execução assíncrona |
| Flow | Propagação de dados e estado |

### Testes e qualidade

| Tecnologia | Utilização |
|---|---|
| JUnit 4 | Testes unitários |
| kotlinx-coroutines-test | Testes de coroutines |
| AndroidX Test | Testes instrumentados |
| Espresso | Automação de interface |
| Compose UI Test | Testes de interface Compose |
| JaCoCo | Relatórios de cobertura |
| Android Lint | Análise estática |

### Ferramentas

| Ferramenta | Utilização |
|---|---|
| Android Studio | IDE |
| Gradle | Build |
| Gradle Wrapper | Build reproduzível |
| Git | Versionamento |
| GitHub | Repositório e colaboração |
| GitHub Actions | Integração contínua |
| JMeter | Testes de carga SQL desktop |
| Python | Processamento de métricas |
| ReportLab | Geração de relatórios |

---

## 🏗️ Arquitetura

O projeto utiliza uma arquitetura baseada em **MVVM (Model-View-ViewModel)**, com casos de uso e Repository Pattern.

```mermaid
flowchart TD
    A[Interface - Jetpack Compose] --> B[ViewModels]
    B --> C[Use Cases]
    C --> D[Repository Interfaces]
    D --> E[Repository Implementations]
    E --> F[Room]
    E --> G[Firebase Authentication]
    E --> H[Cloud Firestore]
    B --> I[WorkManager]
```

### Camadas

**UI**

- Telas Compose.
- Componentes reutilizáveis.
- Navegação.
- ViewModels.
- Gerenciamento de estado.

**Domain**

- Modelos.
- Regras de negócio.
- Casos de uso.
- Interfaces de repositório.

**Data**

- Implementações dos repositórios.
- Entidades e DAO.
- Room.
- Firebase.
- Clientes de serviços externos.
- Workers.

### Fluxo

```text
Compose
   ↓
ViewModel
   ↓
Use Cases
   ↓
Repository
   ↓
Room / Firebase
```

A integração conversacional é desacoplada da persistência. O conteúdo gerado pelo fluxo preparado não é cadastrado automaticamente: a confirmação do usuário reutiliza o fluxo de registro de demandas.

Mais detalhes: [Arquitetura](docs/arquitetura.md).

---

## 🗄️ Banco de dados

O aplicativo utiliza persistência local com Room e persistência remota com Cloud Firestore.

### Room

- Entidades e DAO.
- Persistência local.
- Migrações de schema.
- Consultas e filtros.
- Integração com repositórios.

<sub>O banco local está na versão de schema 4, com migrações 1→2, 2→3 e 3→4. Essa numeração representa o schema do banco, não a versão da biblioteca Room.</sub>

### Cloud Firestore

- Armazenamento remoto das demandas.
- Organização por usuário autenticado.
- Integração com Firebase Authentication.

O acesso aos dados remotos deve respeitar o UID do usuário autenticado e as regras de segurança do Firebase.

---

## 🔥 Integração Firebase

O projeto utiliza Firebase Authentication e Cloud Firestore.

### Firebase Authentication

- Cadastro de usuário.
- Login.
- Identidade autenticada.
- Vinculação de registros ao usuário.

### Cloud Firestore

- Persistência remota das demandas.
- Organização dos registros por usuário.
- Sincronização conforme a implementação existente.

### Configuração

Para executar o aplicativo, é necessário configurar um projeto Firebase e o aplicativo Android correspondente.

1. Crie um projeto no Firebase.
2. Adicione o aplicativo Android ao projeto.
3. Configure Firebase Authentication com o método de autenticação utilizado.
4. Configure o Cloud Firestore.
5. Disponibilize localmente o arquivo de configuração Firebase exigido pelo build.
6. Revise as regras de segurança para restringir o acesso aos dados do usuário autenticado.

> Não publique credenciais privadas, chaves de serviço ou dados sensíveis.

---

## 🤖 Integração conversacional

O projeto possui uma infraestrutura preparada para futura integração com um assistente conversacional.

A estrutura inclui:

- Interface conversacional.
- ViewModel.
- Contratos.
- Cliente HTTPS.
- Fluxo de consentimento.
- Recepção de rascunho.
- Revisão e correção pelo usuário.
- Confirmação antes do registro.

### Estado atual

<sub>O assistente ainda não está conectado a um provedor real de IA.</sub>

A configuração futura prevê uma URL pública HTTPS por meio da propriedade Gradle `vozCidada.aiProxyUrl`.

A implementação definitiva ainda necessita de:

- Backend ou proxy.
- Integração com provedor de IA.
- Autenticação do proxy.
- Limites de utilização.
- Definições de privacidade.
- Proteção de dados.

Documentação: [Integração conversacional](docs/ia-conversacional.md).

---

## 💻 Como executar

### Pré-requisitos

- Android Studio compatível com o AGP configurado.
- Android SDK conforme exigido pelo projeto.
- JDK 21 para o daemon Gradle.
- Emulador Android ou dispositivo físico.
- Android 8.0/API 26 ou superior.
- Internet para baixar dependências e acessar Firebase.

### 1. Clonar o repositório

```bash
git clone https://github.com/YuriHr3/Ajuda_Cidadao.git
```

### 2. Entrar no diretório

```bash
cd Ajuda_Cidadao
```

### 3. Abrir no Android Studio

Abra a pasta do projeto no Android Studio e aguarde a sincronização do Gradle.

### 4. Configurar Firebase

Disponibilize localmente a configuração Firebase exigida pelo projeto.

### 5. Executar

Inicie um emulador ou conecte um dispositivo Android e execute a configuração `app`.

### Build pelo terminal

Linux/macOS:

```bash
./gradlew assembleDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug
```

APK Debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🧪 Testes e qualidade

O projeto possui testes unitários, testes instrumentados, validações de build, lint e relatórios de cobertura.

### Testes

- Testes unitários.
- Testes de coroutines.
- Testes instrumentados.
- Testes de interface.
- Testes de persistência.
- Testes de migração.
- Testes de cancelamento e retenção.

### Resultados históricos

<sub>Resultados registrados em 30/11/2026 para a entrega da PR #24. São dados históricos anteriores à integração Firebase e não representam uma nova execução a cada alteração.</sub>

| Métrica | Resultado |
|---|---:|
| Testes unitários | 60 aprovados |
| Instrumentados locais | 23 aprovados |
| Instrumentados CI — PR #24 | 23 aprovados |
| Erros de lint | 0 |
| Cobertura central de linhas | 93,05% |
| Linhas centrais cobertas | 241/259 |
| Cobertura global de linhas | 17,03% |
| Linhas globais cobertas | 267/1568 |
| Gate central | Aprovado |
| Limite central | 70% |
| Consultas JMeter | 200 |
| Erros JMeter | 0 |
| p95 JMeter | 10 ms |

<sub>Os resultados são referentes ao escopo de validação anterior à integração Firebase. Eles não comprovam cobertura da integração remota, regras de segurança ou isolamento entre usuários.</sub>

### Cobertura

A cobertura central considera o escopo definido na configuração JaCoCo, incluindo modelos, casos de uso, implementações de repositórios, ViewModels e helpers autorais selecionados.

A cobertura global inclui também UI, tema e código gerado.

**93,05% de cobertura central não representa 93,05% de cobertura do aplicativo inteiro.**

### Executar testes

Windows:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Relatórios de cobertura:

```powershell
.\gradlew.bat jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage
```

Testes instrumentados:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Linux/macOS:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage
./gradlew connectedDebugAndroidTest
```

> `assembleDebugAndroidTest` compila o APK de testes instrumentados. A execução dos testes exige um dispositivo ou emulador conectado.

### Relatórios

- Testes unitários: `app/build/reports/tests/testDebugUnitTest/`
- Lint: `app/build/reports/lint-results-debug.html`
- JaCoCo: `app/build/reports/jacoco/`

Documentação:

- [Estratégia de testes](docs/estrategia_testes.md)
- [Qualidade](docs/qualidade.md)
- [Evidências](docs/evidencias/README.md)

---

## ⚙️ CI/CD

O projeto utiliza GitHub Actions para integração contínua.

### Pipeline

O workflow é executado em:

- Push nas branches.
- Pull Requests para `main`.
- Execução manual.

### Jobs

| Job | Responsabilidade |
|---|---|
| Test and Build | Testes unitários, lint, builds, cobertura e validações |
| Room and UI E2E | Testes instrumentados em emulador Android |

### Artefatos

A pipeline pode disponibilizar:

- APK Debug.
- APK de testes.
- Relatórios de testes.
- Relatórios de cobertura.

### Estado histórico da CI

<sub>Registro de 30/11/2026, referente às execuções documentadas da PR #24 e da main naquele período.</sub>

- PR #24: dois jobs aprovados.
- Execução da main posterior: Test and Build aprovado, Room and UI E2E falhou por problema de foco do Espresso (`RootViewWithoutFocusException`).

A falha histórica de instrumentação foi documentada e não deve ser interpretada como aprovação integral da pipeline naquele registro.

> O projeto possui CI, mas não possui deploy automatizado ou publicação automatizada na Google Play Store.

---

## 📚 Documentação

| Documento | Descrição |
|---|---|
| [Requisitos](docs/requisitos.md) | Escopo, RF, RNF, regras e personas |
| [Histórias de usuário](docs/historias_usuario.md) | Histórias e critérios de aceitação |
| [BDD — demandas](docs/features/demandas.feature) | Especificações Gherkin |
| [BDD — chat](docs/features/chat.feature) | Especificações Gherkin |
| [Rastreabilidade](docs/rastreabilidade.md) | Requisitos, implementação e testes |
| [Arquitetura](docs/arquitetura.md) | Organização e camadas |
| [Estratégia de testes](docs/estrategia_testes.md) | Plano e métricas |
| [Qualidade](docs/qualidade.md) | Metas, resultados e pendências |
| [Relatório de qualidade](docs/relatorio-qualidade-voz-cidada.pdf) | Relatório PDF |
| [Evidências](docs/evidencias/README.md) | Capturas, logs, métricas e CI |
| [Conformidade acadêmica](docs/conformidade-academica.md) | Matriz de conformidade |
| [Roteiro de demonstração](docs/roteiro_demo.md) | Roteiro do MVP |
| [Perguntas de defesa](docs/perguntas_defesa.md) | Perguntas e respostas |
| [Elicitação](docs/elicitation/) | Documentos e instrumentos |
| [Integração conversacional](docs/ia-conversacional.md) | Contrato e pendências |
| [Uso de IA na qualidade](docs/uso_ia_qualidade.md) | Registro de utilização |
| [Equipe](docs/equipe.md) | Responsabilidades |

---

## 👥 Equipe

| Integrante | Responsabilidade |
|---|---|
| Yuri de Lima Gomes | Testes, documentação e design |
| Jefferson Yuri da Silva Ferreira | Design |
| Matheus Vinícius Niris do Nascimento | Testes e documentação |
| Raphael Gutemberg da Silva Santos | Banco de dados e IA |

Detalhes: [Responsabilidades da equipe](docs/equipe.md).

---

## ⚠️ Limitações e pendências

- **IA:** integração com provedor real ainda não implementada.
- **Segurança:** auditoria completa de vulnerabilidades pendente.
- **Acessibilidade:** avaliação manual aprofundada com TalkBack pendente.
- **Desempenho:** medições de latência da interface pendentes.
- **Pesquisa com usuários:** não foram realizadas coletas reais.
- **Firebase:** é necessário ampliar a validação automatizada das regras, isolamento por UID, sincronização e falhas.
- **Dados locais:** Room sem criptografia de aplicação; backup automático desabilitado.
- **Escopo:** não possui painel administrativo, envio oficial, mapa, notificações, indicadores, edição de demandas ou exclusão manual.
- **Integração pública:** não possui integração oficial com órgãos governamentais.
- **Build:** há aviso conhecido relacionado à versão do AGP e ao SDK de compilação.

---

## 🤝 Contribuição

1. Atualize a branch `main`.
2. Crie uma branch específica para a mudança.
3. Mantenha alterações focadas.
4. Execute testes e validações pertinentes.
5. Verifique o `git diff`.
6. Abra uma Pull Request para `main`.
7. Aguarde revisão antes do merge.

Sugestões de nomenclatura:

```text
feat/
fix/
docs/
qa/
refactor/
```

Não versione credenciais, dados pessoais ou configurações locais.

---

## 📄 Licença

Projeto desenvolvido para fins acadêmicos.

Uma licença formal de distribuição ainda não está especificada.

---

<p align="center">

**Voz Cidadã — A voz da comunidade em um só lugar.**

</p>
