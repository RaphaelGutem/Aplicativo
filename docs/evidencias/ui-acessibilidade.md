# UI e acessibilidade — Perfil e Redefinição de senha

Validação em 30/11/2026, branch `qa/ui-accessibility`. Continuação das alterações locais existentes, sem recriar o design system.

## Implementação

- **Perfil:** usuário demonstrativo Yuri (mesma identificação da Home), aviso sobre as limitações da conta e ação Sair. Acesso pelo avatar da Home e pela aba Perfil.
- **Redefinição:** acesso por “Esqueci minha senha”, campo de e-mail ou usuário, validação de vazio/espaços e orientação após Continuar. Não envia mensagens, armazena credenciais nem altera senha. Digitar após uma tentativa inválida não dispara a orientação automaticamente.
- Mantida a navegação por `telaAtual` e reutilizados `AppTopBar`, `AppBottomBar`, `AppTextField`, `InfoCard`, `PrimaryButton`, cores, tipografia e formas existentes. A barra compartilhada conecta Início, Nova demanda, Demandas e Perfil, inclusive a partir dos detalhes.

## Correções pontuais

- Resolvidos os imports que impediam a compilação da implementação inicial; corrigido título ausente no cabeçalho com Voltar.
- Avatar com área de 48 dp, papel de botão e ação “Abrir perfil”; títulos de cabeçalho marcados como headings. Erro e feedback da Redefinição possuem região de anúncio acessível.
- Perfil e Redefinição roláveis; botões compartilhados usam altura mínima, permitindo crescimento do texto.
- Corrigida a medição dos dois cards menores da Home: ambos estavam colapsados. “Acompanhar” agora abre a listagem existente.
- Cadastro e Detalhes usam o cabeçalho existente e não duplicam insets do Scaffold externo. Cadastro ganhou Voltar; Detalhes permite rolagem. Categoria, prioridade e status usam rótulos legíveis em português.
- Texto âmbar do status “Em análise” escurecido no mesmo tom para melhorar contraste.

## Execução automatizada

| Verificação | Resultado real |
|---|---|
| `testDebugUnitTest` | 25 testes, zero falhas/erros |
| `lintDebug` | Sucesso; avisos não bloqueantes permanecem no relatório local |
| `assembleDebug` e `assembleDebugAndroidTest` | Sucesso |
| `git diff --check` | Sem erros |
| `connectedDebugAndroidTest` | 5 testes aprovados no emulador |
| Reexecução no APK final via `adb shell am instrument -w -r com.example.ajudacidado.test/androidx.test.runner.AndroidJUnitRunner` | `OK (5 tests)` |

Os três testes novos em `FluxosUiInstrumentedTest.kt` verificam validações do login, Home/Perfil/Sair, Redefinição (vazio, espaços, orientação e retorno), estado vazio, cadastro bloqueado por espaços, registro, detalhes e retorno. Usam um Repository fake para isolar a UI. Os outros dois testes existentes verificam o contexto Android e o DAO Room em memória. A execução final por ADB manteve os APKs instalados.

Relatórios locais: `app/build/reports/tests/testDebugUnitTest/`, `app/build/reports/lint-results-debug.html` e `app/build/reports/androidTests/connected/`. Artefatos de build não são versionados. O build ainda alerta sobre AGP 9.2.1 testado até compile SDK 37.0, enquanto o projeto usa 37.1.

## Inspeção do aplicativo real

Emulador `Pixel_9_Pro`, Android 17, tela 1280 × 2856 px, densidade 480 dpi (~427 × 952 dp). Capturas por ADB, inspecionadas visualmente; nenhuma imagem simulada. A demanda “Verificacao UI teste” foi criada pelo formulário para esta verificação, usando Room real. Não representa uma solicitação de cidadão.

| Fluxo observado | Evidência em `ui-captures/` |
|---|---|
| Login e entrada demonstrativa | [login.png](ui-captures/login.png) |
| Home e ações restauradas | [home.png](ui-captures/home.png) |
| Lista sem registros, antes do cadastro | [lista-vazia.png](ui-captures/lista-vazia.png) |
| Cadastro vazio: registrar desabilitado | [cadastro-inicial.png](ui-captures/cadastro-inicial.png) |
| Cadastro preenchido e registro na lista | [cadastro-valido.png](ui-captures/cadastro-valido.png), [listagem.png](ui-captures/listagem.png) |
| Detalhes e retorno à lista | [detalhes.png](ui-captures/detalhes.png) |
| Demanda ainda presente após force-stop, reabertura e nova entrada | [persistencia.png](ui-captures/persistencia.png) |
| Perfil e saída para login | [perfil.png](ui-captures/perfil.png) |
| Redefinição: início, erro e orientação demonstrativa | [redefinicao-senha.png](ui-captures/redefinicao-senha.png), [redefinicao-invalida.png](ui-captures/redefinicao-invalida.png), [redefinicao-feedback.png](ui-captures/redefinicao-feedback.png) |

## Acessibilidade básica e limites

- Árvore UIAutomator inspecionada: campos com rótulos, senha mascarada, controle “Mostrar senha”, botão “Voltar” e destinos inferiores com texto. Avatar medido em 144 × 144 px (48 dp) e botões primários em pelo menos 156 px (52 dp).
- Login, Perfil e Redefinição foram abertos com fonte a 130% e inspecionados: texto e ações principais visíveis. Evidências: [login](ui-captures/login-fonte-130.png), [perfil](ui-captures/perfil-fonte-130.png), [redefinição](ui-captures/redefinicao-fonte-130.png). A escala original 1.0 foi restaurada.
- Contraste calculado com luminância relativa sRGB dos tokens: verde/branco **8,36:1**, cinza/creme **4,94:1**, texto principal/creme **16,15:1**, erro/creme **6,06:1**. Chip análise: **3,82:1 → 4,89:1** após a correção. Estas medições não avaliam todos os estados, imagens ou controles.
- Não foi executado teste manual com TalkBack, Switch Access, usuários reais ou todas as dimensões/níveis de fonte. Não há declaração de conformidade formal de acessibilidade. Teclado virtual não foi validado visualmente; o emulador usa entrada por teclado físico/ADB e os testes fecham o IME quando necessário.
- O sino da Home ainda não possui fluxo de notificações real; permanece fora desta entrega. Login e recuperação continuam demonstrativos. Não foram implementados backend, autenticação, edição de perfil ou envio de e-mail.
