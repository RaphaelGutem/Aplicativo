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

A aplicação registra título, descrição, categoria e localização opcional, permite consultar e cancelar demandas ativas e mantém os registros no Room. Demandas canceladas ou recusadas ficam disponíveis por pelo menos 24 horas antes da exclusão automática. Um perfil de cidadão (nome e e-mail) pode ser cadastrado localmente e aparece na Home e no Perfil.

> **Escopo atual:** MVP Android com persistência local. O aplicativo ainda não possui backend remoto nem autenticação real.

## Funcionalidades

### Disponíveis no MVP

- **Login demonstrativo:** interface de entrada com validações locais; não representa autenticação real.
- **Cadastro de cidadão local:** nome obrigatório e e-mail com validação básica, persistidos no Room. Há um perfil por instalação; novo cadastro não sobrescreve o anterior. Não são solicitados CPF, data de nascimento ou senha para esse perfil.
- **Perfil:** apresenta os dados cadastrados; sem cadastro, mantém a identificação demonstrativa. Sair retorna ao login e preserva os dados locais.
- **Redefinição demonstrativa:** valida a entrada e explica que nenhum e-mail é enviado ou senha alterada.
- **Home:** painel inicial com acesso às ações principais e demandas recentes.
- **Cadastro de demandas:** registro de título, descrição, categoria e localização opcional.
- **Validação de formulário:** validação dos campos necessários antes do registro.
- **Persistência local:** armazenamento utilizando Room.
- **Listagem de demandas:** consulta dos registros existentes.
- **Busca e filtros:** recursos de consulta presentes no fluxo de demandas.
- **Detalhamento:** visualização dos dados de uma demanda selecionada.
- **Cancelamento persistente:** nos detalhes, exige confirmação e registra o status e sua data. Permitido em Recebida, Em análise e Em andamento; Resolvida, Recusada e Cancelada não podem ser canceladas. Não há desfazer.
- **Status e filtros:** Recebida, Em análise, Em andamento, Resolvida, Recusada e Cancelada. Canceladas continuam visíveis na lista e podem ser filtradas por status.
- **Retenção de 24 horas:** somente Canceladas e Recusadas são excluídas permanentemente depois do prazo. WorkManager executa a limpeza em segundo plano e ela também ocorre antes das consultas ao Room. Não depende de timer na tela. A execução pode atrasar por restrições do Android ou cautela com o relógio; veja [regras e limites da retenção](docs/evidencias/retencao-demandas.md).

### Fora do escopo atual / planejado

- Backend e sincronização entre dispositivos.
- Autenticação real, gerenciamento de sessão e recuperação de senha.
- Autenticação de cidadãos e edição/exclusão do perfil local.
- Edição e exclusão de demandas.
- Painel administrativo.
- Atualização de status por agentes ou administradores.
- Notificações.
- Mapeamento geográfico.
- Dashboard de indicadores.
- Recursos de Inteligência Artificial.

Os itens planejados não são considerados funcionalidades implementadas. O perfil local não é uma conta on-line, não valida identidade ou propriedade do e-mail e não associa demandas a usuários autenticados. Todos os registros pertencem à instalação local.

## Interface

A interface utiliza Jetpack Compose e Material 3, com um design system compartilhado e identidade visual baseada em tons de verde.

O launcher usa o megafone do Voz Cidadã em ícone adaptativo, com fallback em cinco densidades. A inicialização utiliza a SplashScreen oficial AndroidX, com fundo creme e transição para o login sem atraso artificial. Implementação e capturas reais: [ícone e splash](docs/evidencias/app-icon-splash.md).

O redesign visual está sendo desenvolvido por etapas e branches isoladas, preservando os fluxos funcionais do MVP.

Capturas reais da interface estão em [`docs/evidencias/ui-captures/`](docs/evidencias/ui-captures/). As imagens abaixo foram obtidas na validação anterior de UI; a identidade visual foi preservada na extensão de cadastro/cancelamento.

<img src="docs/evidencias/ui-captures/home.png" width="240" alt="Home do Voz Cidadã com ações principais" />
<img src="docs/evidencias/ui-captures/listagem.png" width="240" alt="Listagem de demandas persistidas" />

Capturas da extensão de cadastro/cancelamento, anteriores à regra de retenção, com dados identificados como teste no emulador. O aviso atual de exclusão está na [evidência de retenção](docs/evidencias/retencao-demandas.md):

<img src="docs/evidencias/cadastro-cancelamento/cadastro.png" width="240" alt="Cadastro local de cidadão com os campos nome e e-mail" />
<img src="docs/evidencias/cadastro-cancelamento/perfil-local.png" width="240" alt="Perfil local preenchido no emulador" />
<img src="docs/evidencias/cadastro-cancelamento/confirmacao.png" width="240" alt="Confirmação antes de cancelar uma demanda" />
<img src="docs/evidencias/cadastro-cancelamento/cancelada.png" width="240" alt="Demanda mantida no histórico com status Cancelada" />

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Kotlin | Linguagem de programação |
| Android | Plataforma |
| Jetpack Compose | Interface declarativa |
| Material 3 | Componentes e padrões de UI |
| Room | Persistência local |
| WorkManager | Limpeza persistente de demandas expiradas |
| ViewModel | Estado e lógica de apresentação |
| Coroutines e Flow | Operações assíncronas e observação do perfil local |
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

O perfil usa `CidadaoViewModel` → `CadastrarCidadaoUseCase`/`CidadaoRepository` → Room. A validação fica no domínio e o perfil é observado por Flow. O cancelamento usa `DemandaViewModel` → `CancelarDemandaUseCase` → Repository/DAO: o caso de uso verifica o estado e o SQL faz um `UPDATE` condicional, impedindo transições concorrentes de estados terminais. Não há exclusão no cancelamento.

O banco está na versão 4. A migração 3→4 adiciona a data de alteração do status e os checkpoints de tempo, sem excluir registros. As migrações 1→2 e 2→3 permanecem registradas. Para Canceladas/Recusadas legadas sem data conhecida, a primeira limpeza inicia uma janela completa de 24 horas; não se presume a data de entrada no estado a partir da criação da demanda.

O `LimpezaDemandasWorker` chama o caso de uso de limpeza e o Repository. O prazo combina a data UTC do estado com tempo monotônico persistido e identificação da inicialização do dispositivo. A exclusão e a conferência do estado/data acontecem em uma transação Room, protegendo contra decisões antigas e execuções simultâneas. Mudanças de estado realizadas pelo Repository reiniciam a marcação; atualizar dados sem mudar o estado não renova o prazo.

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
- JDK 17 (também utilizado no CI).
- Android SDK correspondente a `compileSdk` 37.1, conforme a configuração Gradle versionada.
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

O cadastro é acessado pelo link **Cadastre-se** do login. Após salvar o perfil, volte ao login e use dados não vazios para entrar no modo demonstrativo. Para cancelar, abra uma demanda ativa, toque **Cancelar demanda** e confirme. Use dados de demonstração: o banco local não tem criptografia de aplicação; backup automático está desabilitado.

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

Com emulador/dispositivo, a suíte instrumentada pode ser executada por `connectedDebugAndroidTest`. A validação desta extensão também utiliza o runner ADB diretamente para manter o app instalado. Os testes Room usam bancos de teste isolados; os testes Compose usam Repository fake.

### Resultados e limites da evidência

Validação da extensão de retenção em 30/11/2026:

| Verificação | Resultado comprovado |
|---|---|
| `testDebugUnitTest` | **47 testes aprovados**, zero falhas/erros |
| `lintDebug` | Sucesso: zero erros, 19 avisos não bloqueantes |
| `assembleDebug` e `assembleDebugAndroidTest` | Sucesso |
| `git diff --check` | Sem erros |
| Instrumentação via ADB, Pixel_9_Pro / Android 17 | **16 testes aprovados** (`OK (16 tests)`) |

Os testes cobrem validação e normalização do perfil, preservação de perfil existente, ViewModels, Repository, confirmação e atualização visual do cancelamento, restrição de estados e persistência. A retenção acrescenta testes de limites de 24 horas, alterações do relógio, reboot simulado, checkpoints repetidos, migração 3→4, mudança de estado, exclusão definitiva/reabertura e Worker com sucesso/retry/cancelamento. Na UI, dispensar a confirmação mantém a demanda intacta.

No aplicativo instalado no emulador, foram verificados o cadastro, a exibição do perfil, a confirmação e o cancelamento. Após encerrar o processo e reabrir o app, nome/e-mail continuaram disponíveis e a demanda permaneceu na lista e nos detalhes como Cancelada, sem oferecer novo cancelamento. As capturas foram inspecionadas visualmente; isso não substitui teste com usuários ou TalkBack.

Relatórios unitários/lint ficam em `app/build/reports/`; a saída instrumentada desta execução está versionada em [`docs/evidencias/retencao-demandas/instrumentacao.txt`](docs/evidencias/retencao-demandas/instrumentacao.txt). Capturas anteriores de cadastro/cancelamento estão em [`docs/evidencias/cadastro-cancelamento/`](docs/evidencias/cadastro-cancelamento/).

Os resultados específicos da regra de retenção estão em [retencao-demandas.md](docs/evidencias/retencao-demandas.md). Os cenários de 24 horas usam relógio injetado em bancos isolados, sem adiantar o relógio real do dispositivo.

A medição histórica de JaCoCo na entrega `6e1038c` foi **94,68% central (89/94 linhas)** e **11,32% global (98/866)**. São escopos diferentes e anteriores a esta extensão; os novos fluxos não estão incluídos nessa medição. Não se apresenta esse percentual como cobertura atual da aplicação inteira. Configuração e relatórios: `jacocoCoreCoverageReport` e `jacocoTestDebugUnitTestReport`, em `app/build/reports/jacoco/`.

O CI executa testes unitários, lint e build em push/PR para `main`. Não executa instrumentados, scanner ou distribuição automática. Execuções remotas históricas verificadas estão em [`ci-cd.md`](docs/evidencias/ci-cd.md); não representam uma execução nova desta branch.

### Limitações conhecidas

- Login e redefinição demonstrativos; sem backend, sessão autenticada ou envio de e-mail.
- Um perfil local por instalação, sem edição/exclusão nesta versão; dados não sincronizados e não criptografados pelo app.
- Cancelamento é local, sem envio a órgão público e sem autorização por usuário; não equivale a atendimento oficial.
- Não há interface de recusa administrativa; a retenção de `RECUSADA` é aplicada aos registros nesse estado, sem criar um novo fluxo administrativo.
- O Android não garante execução no instante exato das 24 horas. Após reboot, o tempo desligado e o intervalo sem checkpoint anterior são desconsiderados por cautela; isso pode atrasar a exclusão. Não há fonte de horário remoto confiável no MVP.
- Instrumentos de elicitação preparados, mas sem coleta real com usuários. Scanner de vulnerabilidades e teste manual com TalkBack não executados.
- Aviso conhecido do build: AGP 9.2.1 testado até compile SDK 37.0, enquanto o projeto usa 37.1.

## Documentação

Documentos acadêmicos e técnicos disponíveis no repositório:

- [`docs/requisitos.md`](docs/requisitos.md) — requisitos, escopo, personas e regras.
- [`docs/elicitation/`](docs/elicitation/) — protocolo, instrumento e modelos vazios para coleta de feedback.
- [`docs/features/demandas.feature`](docs/features/demandas.feature) — cenários de comportamento em Gherkin.
- [`docs/estrategia_testes.md`](docs/estrategia_testes.md) — estratégia de testes.
- [`docs/qualidade.md`](docs/qualidade.md) — consolidação histórica da base `3d58516`; o escopo ampliado desta branch está descrito neste README.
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
- [x] Cadastro e perfil de cidadão locais.
- [x] Cancelamento persistente com confirmação e retenção antes da exclusão automática.
- [x] Limpeza persistente de Canceladas e Recusadas após 24 horas verificadas.
- [x] Redefinição de senha demonstrativa.
- [x] Home.
- [x] Testes unitários e workflow inicial de CI.
- [ ] Finalizar redesign visual das telas do MVP.
- [ ] Backend e persistência remota.
- [ ] Autenticação real.
- [ ] Autenticação e gerenciamento de conta do cidadão.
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
