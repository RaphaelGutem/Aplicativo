
<div align="center">

# Voz Cidadã

**Uma plataforma digital para aproximar a população dos problemas e necessidades da comunidade.**

![Android](https://img.shields.io/badge/Plataforma-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Linguagem-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Database-Room-59666C?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Em%20desenvolvimento-orange?style=for-the-badge)

[Visão geral](#sobre-o-projeto) · [Problemática](#problemática) · [Solução](#solução-proposta) · [Objetivos](#objetivos) · [Funcionalidades](#funcionalidades) · [Demonstração](#demonstração) · [Tecnologias](#tecnologias) · [Arquitetura](#arquitetura) · [Estrutura](#estrutura-do-projeto) · [CI](#testes-e-integração-contínua) · [Execução](#como-executar) · [Roadmap](#roadmap) · [Equipe](#equipe) · [Licença](#licença)

</div>

---

<a id="sobre-o-projeto"></a>

## Sobre o projeto

O **Voz Cidadã** é uma aplicação Android que busca facilitar a participação cidadã, oferecendo um meio digital para registrar e organizar demandas relacionadas a problemas e necessidades da comunidade.

A proposta é centralizar manifestações como reclamações, sugestões e solicitações, contribuindo para uma comunicação mais organizada entre a população e os responsáveis pela gestão pública.

O projeto está sendo desenvolvido como parte de um **Projeto Integrado acadêmico**, com implementação progressiva de seu MVP.

<a id="problemática"></a>

## Problemática

A população enfrenta dificuldades para expressar suas necessidades e participar efetivamente das decisões públicas. Manifestações podem ficar dispersas em diferentes canais, dificultando sua organização, identificação e análise.

A falta de centralização também pode tornar mais difícil compreender quais problemas afetam a comunidade e acompanhar as demandas registradas.

<a id="solução-proposta"></a>

## Solução proposta

O Voz Cidadã propõe uma aplicação que permite registrar demandas comunitárias em um único ambiente digital.

Cada registro pode conter título, descrição, categoria, prioridade e localização, além de informações de status que permitem organizar e acompanhar o ciclo de vida de uma demanda.

A aplicação possui uma estrutura baseada em camadas, separando interface, regras de negócio e persistência de dados, permitindo a evolução do protótipo para uma solução integrada com serviços remotos.

<a id="objetivos"></a>

## Objetivos

- Facilitar o registro de problemas e necessidades da comunidade.
- Organizar manifestações por categorias.
- Permitir a consulta das demandas registradas.
- Facilitar o acompanhamento do status das demandas.
- Estruturar informações que possam apoiar etapas futuras de análise.
- Desenvolver uma plataforma que incentive a participação cidadã.

<a id="funcionalidades"></a>

## Funcionalidades

### Implementadas no protótipo atual

- **Cadastro de demandas:** registro de título, descrição, categoria e localização opcional.
- **Validação:** impede o registro quando informações obrigatórias estão ausentes.
- **Persistência local:** armazenamento das demandas utilizando Room.
- **Listagem:** visualização das demandas registradas.
- **Busca:** pesquisa de demandas.
- **Filtros:** filtragem por categoria e status.
- **Detalhamento:** visualização das informações de uma demanda selecionada.
- **Cancelamento:** permite ao cidadão cancelar uma demanda, mediante confirmação.
- **Status de demandas:** estruturação dos estados de acompanhamento.
- **Cadastro de cidadão:** interface para preenchimento de dados pessoais, incluindo validações de campos.
- **Login:** interface de autenticação com validações locais.
- **Tela inicial:** área principal de navegação do cidadão.
- **Limpeza automática:** demandas canceladas ou recusadas são removidas após 24 horas.
- **Limpeza periódica:** utilização do WorkManager para executar tarefas de manutenção do banco de dados.
- **Modelo de dados:** categorias, status e níveis de prioridade definidos no domínio.

### Funcionalidades em desenvolvimento ou planejadas

- Integração com backend para persistência remota e compartilhamento de dados.
- Autenticação real e gerenciamento de sessões.
- Recuperação de senha.
- Edição de perfil.
- Exclusão de conta.
- Edição de demandas.
- Histórico mais completo das demandas.
- Painel administrativo.
- Gerenciamento e atualização de status por administradores.
- Integração com recursos de Inteligência Artificial.
- Mapeamento geográfico das demandas.
- Sistema de notificações.
- Dashboard para análise de dados e indicadores.

> As funcionalidades futuras não são apresentadas como implementadas no protótipo atual.

<a id="demonstração"></a>

## Demonstração

<!-- Adicione screenshots reais do aplicativo nesta seção. Sugestão: salve as imagens em docs/images/ e utilize Markdown.

<p align="center">
  <img src="docs/images/home.png" width="250" alt="Tela inicial">
  <img src="docs/images/cadastro.png" width="250" alt="Cadastro de demanda">
  <img src="docs/images/listagem.png" width="250" alt="Listagem de demandas">
  <img src="docs/images/detalhes.png" width="250" alt="Detalhes da demanda">
</p>

-->

_Screenshots serão adicionados conforme a evolução do protótipo._

<a id="tecnologias"></a>

## Tecnologias

| Tecnologia | Aplicação no projeto |
|---|---|
| [Kotlin](https://kotlinlang.org/) | Linguagem de desenvolvimento Android |
| [Jetpack Compose](https://developer.android.com/compose) | Construção da interface declarativa |
| [Material 3](https://m3.material.io/) | Componentes e padrões visuais |
| [Room](https://developer.android.com/training/data-storage/room) | Persistência local de dados |
| [Android ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel) | Gerenciamento de estado e lógica da interface |
| [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) | Execução de operações assíncronas |
| [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) | Agendamento de tarefas periódicas |
| [Gradle](https://gradle.org/) | Configuração e build do projeto |
| [Git](https://git-scm.com/) / [GitHub](https://github.com/) | Controle de versão e colaboração |
| [GitHub Actions](https://github.com/features/actions) | Automação de testes, lint e build |

<a id="arquitetura"></a>

## Arquitetura

O código está organizado em camadas, separando interface, regras de domínio e implementação de dados.

```mermaid
flowchart TD
    A[UI - Jetpack Compose] --> B[ViewModel]
    B --> C[Domain - Use Cases / Repository Interface]
    C --> D[Data - Repository Implementation]
    D --> E[Room]
    E --> F[DAO / Database]
```

- **UI:** telas Compose, componentes de navegação e apresentação dos dados.
- **ViewModel:** coordena operações entre interface e domínio.
- **Domain:** modelos, contrato do repositório e casos de uso.
- **Data:** implementação do repositório e conversão entre modelos de domínio e entidades locais.
- **Room:** banco de dados local, DAO e entidade persistida.
- **WorkManager:** execução de tarefas periódicas, incluindo a limpeza de demandas expiradas.

<a id="estrutura-do-projeto"></a>

## Estrutura do projeto

```text
AjudaCidadao/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/ajudacidado/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── dao/
│       │   │   │   │   ├── entity/
│       │   │   │   │   └── AppDatabase.kt
│       │   │   │   └── repository/
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/
│       │   │   │   └── usecase/
│       │   │   ├── ui/
│       │   │   ├── worker/
│       │   │   └── ui.theme/
│       │   └── res/
│       ├── test/
│       └── androidTest/
├── .github/
│   └── workflows/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

<a id="testes-e-integração-contínua"></a>

## Testes e integração contínua

O repositório possui um workflow do **GitHub Actions**, responsável por automatizar verificações do projeto.

O pipeline executa:

1. Testes unitários (`testDebugUnitTest`).
2. Android Lint (`lintDebug`).
3. Build de debug (`assembleDebug`).

![CI](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml/badge.svg)

<a id="como-executar"></a>

## Como executar

### Pré-requisitos

- Android Studio.
- JDK compatível com a configuração Gradle do projeto.
- Emulador Android ou dispositivo físico compatível (API 26 ou superior).

### Passos

1. Clone o repositório:

   ```bash
   git clone https://github.com/YuriHr3/Ajuda_Cidadao.git
   ```

2. Abra a pasta do projeto no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Selecione um emulador ou conecte um dispositivo Android.
5. Execute a configuração `app`.

<a id="roadmap"></a>

## Roadmap

- [x] Estrutura inicial da aplicação Android.
- [x] Interface de cadastro de demandas.
- [x] Persistência local com Room.
- [x] Listagem de demandas.
- [x] Busca e filtros.
- [x] Tela de detalhamento.
- [x] Cancelamento de demandas.
- [x] Cadastro de cidadão (interface e validações locais).
- [x] Login (interface e validações locais).
- [x] Tela inicial do cidadão.
- [x] Limpeza automática de demandas canceladas e recusadas após 24 horas.
- [x] Agendamento periódico da limpeza com WorkManager.
- [x] Testes unitários e pipeline de CI inicial.
- [ ] Backend e persistência remota.
- [ ] Autenticação real.
- [ ] Recuperação de senha.
- [ ] Perfil do cidadão.
- [ ] Edição e gerenciamento de demandas.
- [ ] Painel administrativo.
- [ ] Integração com Inteligência Artificial.
- [ ] Mapeamento geográfico.
- [ ] Notificações.
- [ ] Dashboard e indicadores.
- [ ] Testes ampliados e refinamento final do MVP.

<a id="equipe"></a>

## Equipe

- **Yuri de Lima Gomes**
- **Jefferson Yuri da Silva Ferreira**
- **Matheus Vinícius Niris do Nascimento**
- **Raphael Gutemberg da Silva Santos**

Projeto acadêmico desenvolvido como parte de um Projeto Integrado.

<a id="licença"></a>

## Licença

Este projeto foi desenvolvido para fins acadêmicos. Uma licença de distribuição formal ainda não está especificada no repositório.

---

<div align="center">

**Voz Cidadã — tecnologia como ferramenta de participação social.**

</div>
