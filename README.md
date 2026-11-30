<div align="center">

# Voz Cidadã

**Uma aplicação Android para registrar, organizar e acompanhar demandas da comunidade.**

![Android](https://img.shields.io/badge/Android-26%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Interface-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Persist%C3%AAncia-Room-59666C?style=for-the-badge)
![Status](https://img.shields.io/badge/Projeto-MVP%20em%20desenvolvimento-orange?style=for-the-badge)

[Sobre](#sobre-o-projeto) · [Problema](#problema) · [Solução](#solução) · [Funcionalidades](#funcionalidades) · [Tecnologias](#tecnologias) · [Arquitetura](#arquitetura) · [Executar](#como-executar) · [Testes](#testes-e-ci) · [Documentação](#documentação) · [Roadmap](#roadmap)

</div>

---

## Sobre o projeto

O **Voz Cidadã** é um aplicativo Android desenvolvido para facilitar a participação cidadã por meio do registro e acompanhamento de problemas, necessidades, sugestões e solicitações relacionadas à comunidade.

O projeto busca reunir essas manifestações em um ambiente organizado, permitindo que o cidadão registre demandas, consulte suas informações e acompanhe seus estados.

O aplicativo está sendo desenvolvido como parte de um **Projeto Integrado acadêmico**, com foco na construção e validação de um MVP.

## Problema

Manifestações sobre problemas urbanos e necessidades comunitárias podem ficar dispersas em diferentes canais. Essa dispersão dificulta a organização das informações, a identificação de demandas recorrentes e o acompanhamento das solicitações.

## Solução

O Voz Cidadã oferece um fluxo digital para registrar, armazenar localmente e consultar demandas comunitárias.

A aplicação permite registrar informações como título, descrição, categoria e localização opcional. Os dados são armazenados localmente no dispositivo por meio do Room, e a interface oferece acesso à listagem e ao detalhamento das demandas.

> **Escopo atual:** MVP Android com persistência local. O aplicativo ainda não possui backend remoto nem autenticação real.

## Funcionalidades

### Disponíveis no MVP

- **Login demonstrativo:** interface de entrada com validações locais; não representa autenticação real.
- **Home:** painel inicial com acesso às ações principais e demandas recentes.
- **Cadastro de demandas:** registro de título, descrição, categoria e localização opcional.
- **Validação de formulário:** validação dos campos necessários antes do registro.
- **Persistência local:** armazenamento utilizando Room.
- **Listagem de demandas:** consulta dos registros existentes.
- **Busca e filtros:** recursos de consulta presentes no fluxo de demandas.
- **Detalhamento:** visualização dos dados de uma demanda selecionada.
- **Status:** representação do estado de acompanhamento conforme o modelo do aplicativo.

### Fora do escopo atual / planejado

- Backend e sincronização entre dispositivos.
- Autenticação real, gerenciamento de sessão e recuperação de senha.
- Perfil de cidadão.
- Edição e exclusão de demandas.
- Painel administrativo.
- Atualização de status por agentes ou administradores.
- Notificações.
- Mapeamento geográfico.
- Dashboard de indicadores.
- Recursos de Inteligência Artificial.

Os itens planejados não são considerados funcionalidades implementadas.

## Interface

A interface utiliza Jetpack Compose e Material 3, com um design system compartilhado e identidade visual baseada em tons de verde.

O redesign visual está sendo desenvolvido por etapas e branches isoladas, preservando os fluxos funcionais do MVP.

> Screenshots reais do aplicativo podem ser adicionados em `docs/images/` e referenciados nesta seção após serem organizados no repositório.

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Kotlin | Linguagem de programação |
| Android | Plataforma |
| Jetpack Compose | Interface declarativa |
| Material 3 | Componentes e padrões de UI |
| Room | Persistência local |
| ViewModel | Estado e lógica de apresentação |
| Coroutines | Operações assíncronas |
| Gradle | Build e gerenciamento do projeto |
| KSP | Processamento de código, incluindo Room |
| Git e GitHub | Controle de versão e colaboração |
| GitHub Actions | Automação de verificações |

## Arquitetura

O projeto organiza responsabilidades em camadas, buscando separar interface, regras de negócio e acesso aos dados.

```mermaid
flowchart TD
    A[Interface - Jetpack Compose] --> B[ViewModel]
    B --> C[Domain - Use Cases e Repository]
    C --> D[Data - Repository Implementation]
    D --> E[Room]
    E --> F[DAO e Database]
```

- **UI:** telas, componentes Compose e apresentação.
- **ViewModel:** coordenação do estado e das operações para a interface.
- **Domain:** modelos, interfaces de repositório e casos de uso.
- **Data:** implementação de repositórios e acesso aos dados.
- **Room:** banco local, entidades e DAO.

## Estrutura do projeto

```text
AjudaCidadao/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/ajudacidado/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   └── repository/
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/
│       │   │   │   └── usecase/
│       │   │   ├── ui/
│       │   │   └── ...
│       │   └── res/
│       ├── test/
│       └── androidTest/
├── docs/
├── .github/workflows/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Como executar

### Requisitos

- Android Studio.
- JDK compatível com o Gradle Wrapper do projeto.
- Emulador Android ou dispositivo físico com Android 8.0 (API 26) ou superior.

### Passos

1. Clone o repositório:

   ```bash
   git clone https://github.com/YuriHr3/Ajuda_Cidadao.git
   ```

2. Abra o projeto no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Inicie um emulador ou conecte um dispositivo.
5. Execute a configuração `app`.

## Testes e CI

O workflow do GitHub Actions está configurado para executar verificações do projeto.

Verificações utilizadas:

- Testes unitários: `testDebugUnitTest`
- Android Lint: `lintDebug`
- Build de debug: `assembleDebug`

![CI](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml/badge.svg)

Para executar localmente a partir da raiz do projeto:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

No Windows:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

## Documentação

Documentos acadêmicos e técnicos disponíveis no repositório:

- [`docs/requisitos.md`](docs/requisitos.md) — requisitos, escopo, personas e regras.
- [`docs/elicitation/`](docs/elicitation/) — protocolo, instrumento e modelos vazios para coleta de feedback.
- [`docs/features/demandas.feature`](docs/features/demandas.feature) — cenários de comportamento em Gherkin.
- [`docs/estrategia_testes.md`](docs/estrategia_testes.md) — estratégia de testes.
- [`docs/qualidade.md`](docs/qualidade.md) — relatório e avaliação de qualidade.
- [`docs/perguntas_defesa.md`](docs/perguntas_defesa.md) — apoio à apresentação e defesa.
- [`docs/roteiro_demo.md`](docs/roteiro_demo.md) — roteiro para demonstração.
- [`docs/evidencias/`](docs/evidencias/) — evidências e registros de validação, quando disponíveis.

Consulte os próprios documentos para identificar o que foi executado, o que possui evidência e o que permanece como limitação.

## Roadmap

- [x] Estrutura inicial do aplicativo Android.
- [x] Cadastro de demandas.
- [x] Validação de formulários.
- [x] Persistência local com Room.
- [x] Listagem e consulta de demandas.
- [x] Busca e filtros.
- [x] Detalhamento de demanda.
- [x] Login demonstrativo.
- [x] Home.
- [x] Testes unitários e workflow inicial de CI.
- [ ] Finalizar redesign visual das telas do MVP.
- [ ] Backend e persistência remota.
- [ ] Autenticação real.
- [ ] Perfil do cidadão.
- [ ] Edição e exclusão de demandas.
- [ ] Painel administrativo.
- [ ] Notificações.
- [ ] Mapeamento geográfico.
- [ ] Dashboard e indicadores.
- [ ] Ampliação da cobertura e refinamento de testes.

## Equipe

- **Yuri de Lima Gomes**
- **Jefferson Yuri da Silva Ferreira**
- **Matheus Vinícius Niris do Nascimento**
- **Raphael Gutemberg da Silva Santos**

Projeto acadêmico desenvolvido como parte de um Projeto Integrado.

## Licença

Projeto desenvolvido para fins acadêmicos. Uma licença formal de distribuição ainda não está especificada.

---

<div align="center">

**Voz Cidadã — tecnologia como ferramenta de participação social.**

</div>
