# Integração e E2E Android

Fontes reais: [`app/src/androidTest/java`](../../app/src/androidTest/java/). `DemandaDaoInstrumentedTest`, `CadastroCancelamentoInstrumentedTest` e `RetencaoDemandaInstrumentedTest` usam Room real; `FluxosRoomE2ETest` liga UI, ViewModels, Use Cases, Repository e arquivo Room isolado. O banco de produção não é apagado.

`FluxosUiInstrumentedTest` usa Repository fake e é teste de UI isolado, não E2E de persistência. `AssistenteHttpInstrumentedTest` valida contrato JSON com transporte controlado; não consulta IA real. O cenário de chat com Room usa serviço fake explicitamente para provar que revisão/confirmar antecedem a gravação.

Execução convencional: `./gradlew connectedDebugAndroidTest`. A validação local usou o runner ADB para preservar o app instalado. O runner ADB pode retornar código zero mesmo com falhas: verificar o resumo `OK (N tests)` e ausência de `FAILURES`, não somente o exit code. No CI, o Gradle gerencia e verifica os resultados instrumentados.
