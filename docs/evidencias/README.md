# Evidências de validação real

Verificação mais recente de Perfil, Redefinição e UI básica: [ui-acessibilidade.md](ui-acessibilidade.md), com resultados de 30/11/2026 e capturas em [ui-captures/](ui-captures/). As evidências abaixo preservam a validação histórica de 28/11/2026.

Validação executada em 28/11/2026 no emulador `Pixel_9_Pro` (`emulator-5554`), Android 17, API 37.

| Arquivo | Evidência observada |
|---|---|
| `01-login.png` | Tela inicial de login demonstrativo. |
| `02-login-invalido.png` | Campos de login vazios geram mensagens de validação. |
| `03-home.png` | Entrada realizada e Home exibida. |
| `04-cadastro-invalido.png` | Botão de cadastro desabilitado sem título/descrição. |
| `05-cadastro-valido.png` | Campos preenchidos para uma demanda real de teste. |
| `06-listagem.png` | Demanda registrada exibida na lista. |
| `07-detalhe.png` | Tela de detalhes da demanda selecionada. |
| `08-persistencia-apos-reinicio.png` | Captura após encerrar e reabrir o app; a lista foi acessada novamente sem crash. |

Testes instrumentados foram executados pelo runner ADB direto porque o Gradle não conseguiu baixar um componente UTP devido à indisponibilidade de rede. Resultado real: `OK (2 tests)`, incluindo `DemandaDaoInstrumentedTest` e `ExampleInstrumentedTest`.

O cadastro inicialmente apresentou falha ao acessar uma instalação existente. Foi adicionada e validada a migração Room vazia `1 -> 2`, pois ambas as versões possuem o mesmo esquema; ela preserva os dados e evita a exceção de migração ausente.
