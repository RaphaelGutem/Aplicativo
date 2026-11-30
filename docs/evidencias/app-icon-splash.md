# Ícone e inicialização do Voz Cidadã

## Identidade e recursos

O desenho próprio de megafone retoma o símbolo de comunicação/manifestação já usado em `BrandLogo`, sem alterar esse componente nem as telas. A silhueta simples, as curvas e o contraste seguem os componentes existentes: verde `CivicGreen` (`#0B5A2B`), branco de `onPrimary` e creme `CivicBackground` (`#FAF6EE`). Não há texto no ícone ou na splash.

- Vetores: `drawable/ic_launcher_foreground.xml` e `ic_launcher_background.xml`, em plano de 108dp, com símbolo dentro da área segura central de 66dp.
- Ícones adaptativos normal/redondo em `mipmap-anydpi-v26/`, incluindo camada `monochrome` para launchers com ícones temáticos. A máscara externa é aplicada pelo Android.
- Dez WebP de fallback, normal/redondo, gerados do mesmo vetor: mdpi 48px, hdpi 72px, xhdpi 96px, xxhdpi 144px e xxxhdpi 192px. Substituem os assets do template Android.
- Geração reproduzível: `python docs/branding/gerar_icones.py`, com Python/Pillow disponíveis somente no ambiente de geração. Não adiciona dependência Python ao aplicativo.
- Cores XML em `values/branding.xml`, com valores correspondentes ao tema Compose.
- Rótulo da aplicação corrigido de “Ajuda Cidadão” para “Voz Cidadã”; pacote e banco não foram renomeados.

## Splash e integração

Usa `androidx.core:core-splashscreen:1.2.0`, `Theme.SplashScreen.IconBackground` e `installSplashScreen()` antes de `super.onCreate()`. A Activity inicial usa `Theme.VozCidada.Starting`; `postSplashScreenTheme` retorna ao tema existente. Fundo creme, símbolo branco central sobre verde e saída padrão do sistema, sem Activity adicional, timer, atraso, animação customizada ou condição artificial de retenção.

O fundo da janela normal também usa o creme existente para evitar uma janela branca entre splash e Compose. O atributo `windowLightNavigationBar` foi separado em `values-v27/`, respeitando o minSdk 26. Não houve alteração em telas, navegação, ViewModels, Repository ou Room.

## Validação real — 30/11/2026

Branch `feat/app-icon-splash`, baseada na main `75345ff`.

| Verificação | Resultado |
|---|---|
| `testDebugUnitTest` | 47 testes aprovados, zero falhas/erros |
| `lintDebug` | Zero erros, 18 avisos não bloqueantes |
| `assembleDebug` | Sucesso; APK Debug instalado com `adb install -r`, sem apagar dados |
| `git diff --check` | Sem erros |
| Assets | Dez WebP válidos; dimensões verificadas nas cinco densidades |
| APK | AAPT2 confirmou os dois XMLs adaptativos `mipmap-anydpi-v26` e os fallbacks por densidade |
| Launcher | Ícone adaptativo e nome “Voz Cidadã” inspecionados no Pixel_9_Pro, Android 17/API 37 |
| Inicialização a frio | Processo encerrado, app aberto pelo ícone real do launcher; gravação mostra splash, saída e login |
| Fluxo após abertura | Login demonstrativo → Home → demandas; demanda previamente persistida ainda disponível |

A primeira validação encontrou um atributo de API 27 no tema base e, visualmente, uso indevido do bitmap de fallback no launcher. O atributo foi versionado, os XMLs adaptativos foram colocados no diretório de API 26 e os recursos do módulo foram reconstruídos. A validação final confirmou ícone adaptativo sem o fundo branco extra e splash sem cortes. O lint remanescente inclui uma recomendação de simplificação da pasta `v26` por coincidir com minSdk; ela foi mantida explicitamente para o recurso adaptativo, conforme a organização indicada pela documentação Android.

Evidências reais, sem composições simuladas:

- [Launcher](app-icon-splash/launcher.png): o app verificado é **Voz Cidadã**, pacote `com.example.ajudacidado`; o outro app “Vozcidada” no emulador não foi alterado.
- [Splash](app-icon-splash/splash.png): frame extraído da gravação real, sem prolongar a tela no aplicativo.
- [Login após inicialização](app-icon-splash/login.png).
- [Gravação da abertura](app-icon-splash/inicializacao-real.mp4), iniciada antes do toque no ícone.
- [Recursos de ícone empacotados](app-icon-splash/recursos-apk.txt).

Logs Gradle locais: `build/icon-splash-validacao.txt`; relatórios de testes/lint em `app/build/reports/` (não versionados). Não houve nova medição de cobertura ou verificação desta branch no CI remoto. A validação visual foi realizada somente no emulador Android 17 disponível; APIs anteriores, outros launchers e o modo de ícones temáticos não foram testados em execução.

Referências: [SplashScreen oficial](https://developer.android.com/develop/ui/views/launch/splash-screen/migrate), [ícones adaptativos](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive) e [versão da biblioteca](https://developer.android.com/jetpack/androidx/releases/core).
