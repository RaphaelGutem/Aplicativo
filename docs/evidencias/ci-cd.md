# Validação de CI/CD

Verificação de 30/11/2026, branch `feat/conformidade-academica-chat`. Os registros anteriores ao estado atual continuam no histórico Git. Não há distribuição/deploy automático: o projeto possui CI.

## Configuração atual

Workflow: [ci.yml](../../.github/workflows/ci.yml), nome Android CI. Eventos: push em todas as branches, pull_request com base main e workflow_dispatch. Permissão global `contents: read`.

| Job | Ambiente e comandos | Evidências preservadas |
|---|---|---|
| Test and Build | Ubuntu, Temurin17 e toolchain Gradle; testDebugUnitTest, lintDebug, assembleDebug, assembleDebugAndroidTest, jacocoCoreCoverageReport, jacocoTestDebugUnitTestReport, checkCoreCoverage | JUnit, lint, ambos JaCoCo e APK Debug |
| Room and UI E2E | Ubuntu/KVM, Android15/API35 x86_64, Pixel2, animações desativadas; connectedDebugAndroidTest | XML/HTML dos instrumentados, inclusive em falha |

O gate exige pelo menos70% de linhas centrais e dados/classes não vazios. O escopo inclui modelos/regras, Use Cases, Repository, todos os ViewModels e DAO autoral; exclui do central código Room gerado. UI/tema e gerados permanecem no relatório global, sem meta global de70%.

O emulador utiliza runner descartável, sem dispositivo/conta do usuário. Actions usadas: checkout@v6, setup-java@v5, setup-gradle@v6, upload-artifact@v7.0.2 e android-emulator-runner@v2.38.0.

## Execuções REAIS no GitHub

| Run / código | Evento | Resultado observado |
|---|---|---|
| [46511340575](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46511340575), main47b3306 | push | Sucesso do workflow anterior; evidência histórica |
| [46517783216](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46517783216), babc368 | push da branch atual | Build/unitários aprovados; instrumentação falhou: Acompanhar fora da área visível no emulador menor |
| [46519655778](https://github.com/YuriHr3/Ajuda_Cidadao/actions/runs/46519655778), 7e11990 | push da branch atual | **Dois jobs success**, incluindo os23 testes Android15/API35 |

A correção adicionou rolagem à assertion e usou Perfil na navegação persistente. Não se removeu teste, assertion, job ou gate. Falha de teste/layout foi registrada separadamente do defeito de produto de envio duplicado.

Metadados consultados pela API: [ci-remota.json](auditoria/ci-remota.json). Extrato real do job de instrumentação: [ci-instrumentacao-extrato.txt](auditoria/ci-instrumentacao-extrato.txt). Esse run valida o código7e11990; commits documentais posteriores não são silenciosamente atribuídos a ele.

## Validação local independente

60 unitários aprovados, lint com zero erros/18 avisos, builds Debug e AndroidTest aprovados, gate e relatórios gerados. JaCoCo central241/259=93,05%; global267/1568=17,03%. Instrumentação ADB no Pixel_9_Pro Android17/API37:23/23, zero falhas. Saída em [instrumentacao.txt](auditoria/instrumentacao.txt); métricas em [metricas.json](auditoria/metricas.json).

São execuções distintas: Android17 local e Android15 no GitHub. JMeter desktop não foi acrescentado à CI; execução real e limites em [tests/non-functional](../../tests/non-functional/README.md). Scanner de CVEs não foi concluído por falha de atualização da NVD e não integra os jobs.

## Limites

- Não há deploy, publicação na Play Store ou assinatura de release.
- O job instrumentado demanda mais tempo e recursos de emulador que o build.
- Não houve nova execução de evento pull_request nesta branch antes da abertura do PR; o gatilho está configurado. Sucessos anteriores de PR não são evidência da execução deste código.
- Provedor/backend de IA ausente; testes usam transporte controlado, não um serviço real.
