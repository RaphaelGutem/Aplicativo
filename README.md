<div align="center">

# Voz Cidadã

**Uma aplicação Android para registrar, organizar e acompanhar demandas da comunidade.**

![Android](https://img.shields.io/badge/Android-26%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Interface-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Persist%C3%AAncia-Room-59666C?style=for-the-badge)
[![Cobertura central medida](docs/evidencias/auditoria/cobertura-central.svg)](docs/evidencias/auditoria/metricas.json)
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
- **Nova demanda e assistente preparado:** formulário manual funcional; contrato/cliente HTTPS, consentimento e revisão editável para integração futura. Sem backend configurado, o app explica a indisponibilidade e não inventa respostas. Conversa não grava no Room: somente a confirmação do formulário persiste. [Contrato e limites](docs/ia-conversacional.md).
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
- Serviço real de IA conversacional: integração Android preparada, backend/provedor ainda ausentes.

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

São três módulos funcionais (perfil, registro e acompanhamento) em um módulo Gradle. O chat preparado usa `NovaDemandaViewModel` → `ConversarDemandaUseCase` → `AssistenteHttp`; não acessa o Repository de persistência. A revisão confirma pelo cadastro já existente. [Arquitetura e equivalência das pastas acadêmicas](docs/arquitetura.md).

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

[![CI](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml/badge.svg)](https://github.com/YuriHr3/Ajuda_Cidadao/actions/workflows/ci.yml)

Validação de 30/11/2026 do código `7e11990`. A badge de cobertura acima é uma medição local datada, extraída do XML JaCoCo; a badge CI é o status dinâmico do GitHub.

| Verificação executada | Resultado |
|---|---|
| `testDebugUnitTest` | **60 aprovados**, zero falhas/erros/skips |
| `lintDebug` | Zero erros, 18 avisos |
| `assembleDebug` e `assembleDebugAndroidTest` | Aprovados |
| Instrumentação ADB, Android17/API37, Pixel_9_Pro | **23/23 aprovados** |
| JaCoCo central | **93,05% (241/259 linhas)** |
| JaCoCo global | **17,03% (267/1568 linhas)** |
| `checkCoreCoverage` | Gate >=70% central aprovado |
| JMeter, SQL/SQLite desktop | 200 consultas, zero erros, p95=10ms |
| [CI remota46519655778](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46519655778) | Ambos os jobs aprovados, inclusive23 instrumentados no Android15/API35 |

O central inclui domínio, Use Cases, Repository, todos os ViewModels e DAO autoral. O global inclui também UI/tema e código gerado; os percentuais **não** representam o mesmo escopo. A medição histórica94,68%/11,32% tinha menos código e não é usada como cobertura atual. [Contadores originais e metodologia](docs/estrategia_testes.md).

Execução local na raiz (no Windows usar `.\\gradlew.bat`):

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew jacocoCoreCoverageReport jacocoTestDebugUnitTestReport checkCoreCoverage
./gradlew connectedDebugAndroidTest
git diff --check
```

Instrumentados requerem emulador/dispositivo. Há testes Compose com Repository fake e **dois E2E UI → ViewModel → Use Case → Repository → Room de arquivo real** em banco isolado, sem apagar dados do app instalado. Um E2E usa serviço conversacional controlado, identificado como teste, e verifica ausência de gravação antes da confirmação; isso não comprova IA real.

As regras incluem validação/normalização de perfil e relato, filtros/detalhes, cancelamento/concorrência, retenção24h±1ms e mudança de estado/relógio/reboot, migrações, Worker, erros e limites do chat. [Rastreabilidade EP/BVA](docs/rastreabilidade.md).

A CI dispara em push de qualquer branch, pull_request com base main e execução manual. Jobs: unitários/lint/build/JaCoCo/gate e instrumentação API35; relatórios e APK são preservados como artefatos. Não há CD/deploy. [Configuração e execução real](docs/evidencias/ci-cd.md).

Carga JMeter usa schema Room exportado,100 registros sintéticos,10 usuários x20 consultas e SQL do DAO. Mede SQLite/JDBC desktop, **não** renderização Android ou backend/IA. [Método reproduzível](tests/non-functional/README.md) e [resultados](docs/evidencias/carga/resumo.json). Tentativa de OWASP Dependency-Check parou na atualização NVD por chave ausente/inválida: nenhum scanner de CVEs foi concluído.

Evidências atuais: [métricas/XML](docs/evidencias/auditoria/), [instrumentação](docs/evidencias/auditoria/instrumentacao.txt), [capturas reais](docs/evidencias/auditoria/nova-demanda-manual.png). Registros de versões anteriores permanecem identificados no [índice](docs/evidencias/README.md).

### Limitações conhecidas

- Login e redefinição demonstrativos; sem backend, sessão autenticada ou envio de e-mail.
- Um perfil local por instalação, sem edição/exclusão nesta versão; dados não sincronizados e não criptografados pelo app.
- Cancelamento é local, sem envio a órgão público e sem autorização por usuário; não equivale a atendimento oficial.
- Não há interface de recusa administrativa; a retenção de `RECUSADA` é aplicada aos registros nesse estado, sem criar um novo fluxo administrativo.
- O Android não garante execução no instante exato das 24 horas. Após reboot, o tempo desligado e o intervalo sem checkpoint anterior são desconsiderados por cautela; isso pode atrasar a exclusão. Não há fonte de horário remoto confiável no MVP.
- Personas hipotéticas e benchmarking documental aplicados; instrumentos de coleta preparados, mas **sem coleta real com usuários**. Scanner não concluído (atualização NVD falhou); TalkBack manual e latência UI não medidos.
- Backend/provedor de IA ausentes: não há resposta de modelo real. URL HTTPS pública é a única configuração do cliente; chave de provedor deve ficar no servidor. Não habilitar endpoint público sem autenticação, limitação de uso e política de privacidade; [integração preparada](docs/ia-conversacional.md).
- Aviso conhecido do build: AGP 9.2.1 testado até compile SDK 37.0, enquanto o projeto usa 37.1.

## Documentação

Documentos acadêmicos e técnicos disponíveis no repositório:

- [`docs/requisitos.md`](docs/requisitos.md) — requisitos, escopo, personas e regras.
- [`docs/elicitation/`](docs/elicitation/) — protocolo, instrumento e modelos vazios para coleta de feedback.
- [`docs/features/demandas.feature`](docs/features/demandas.feature) — cenários de comportamento em Gherkin.
- [`docs/estrategia_testes.md`](docs/estrategia_testes.md) — estratégia de testes.
- [`docs/qualidade.md`](docs/qualidade.md) e [PDF de oito páginas](docs/relatorio-qualidade-voz-cidada.pdf) — relatório atualizado, metas, resultados e limites.
- [`docs/historias_usuario.md`](docs/historias_usuario.md) e [`docs/features/chat.feature`](docs/features/chat.feature) — seis histórias, aceite e cenários; não há runner Cucumber executado.
- [`docs/rastreabilidade.md`](docs/rastreabilidade.md) — requisitos, testes EP/BVA, defeito corrigido e densidade observada.
- [`docs/conformidade-academica.md`](docs/conformidade-academica.md) — lacunas iniciais e relatório final de conformidade.
- [`docs/uso_ia_qualidade.md`](docs/uso_ia_qualidade.md) — apoio efetivamente realizado com IA, evidências e limites.
- [`docs/equipe.md`](docs/equipe.md) — papéis confirmados pelos integrantes via solicitante.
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
- [x] Testes unitários, integração/Room e E2E; gate central >=70% e CI com instrumentação.
- [x] Carga SQL/JMeter e evidência reproduzível.
- [x] Cliente/contrato do assistente, consentimento e revisão antes de persistir.
- [ ] Backend/provedor, autenticação e validação de IA real.
- [ ] Finalizar redesign visual das telas do MVP.
- [ ] Backend e persistência remota.
- [ ] Autenticação real.
- [ ] Autenticação e gerenciamento de conta do cidadão.
- [ ] Edição e exclusão de demandas.
- [ ] Painel administrativo.
- [ ] Notificações.
- [ ] Mapeamento geográfico.
- [ ] Dashboard e indicadores.
- [ ] Testes manuais com usuários/TalkBack e cronometração de UI.
- [ ] Varredura de dependências com base NVD disponível.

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
