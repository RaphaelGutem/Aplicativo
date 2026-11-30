# Evidências de validação real

## Firebase Authentication e sincronização por conta — branch feat/firebase-auth-sync

[Evidências, capturas e resultados desta implementação](firebase/README.md): 91 unitários e 36 instrumentados aprovados; lint sem erros/24 avisos; build e gate central aprovados. Cobertura LINE central 350/490=71,43%, global 377/2624=14,37%. SDKs reais contra **emuladores Firebase locais**, sem projeto publicado. [Configuração e limites](../firebase-autenticacao-sync.md). Os resultados abaixo são históricos da base anterior e não incluem a integração Firebase.

## Auditoria acadêmica e integração preparada - 30/11/2026

Código validado:7e11990, branch feat/conformidade-academica-chat. Não existe backend/provedor de IA. Os transportes usados nos testes são identificados como doubles.

| Evidência da base anterior | Conteúdo e limite |
|---|---|
| [metricas.json](auditoria/metricas.json) e XML em [auditoria/](auditoria/) |60 unitários sem falhas/skips; central241/259=93,05%, global267/1568=17,03%; badge local datada |
| [instrumentacao.txt](auditoria/instrumentacao.txt) |23 instrumentados aprovados, Android17/API37 local; inclui dois E2E UI/Room real isolado |
| [ci-remota.json](auditoria/ci-remota.json) e [extrato](auditoria/ci-instrumentacao-extrato.txt) | Dois jobs remotos aprovados no run46519655778;23 instrumentados Android15/API35 |
| [nova-demanda-manual.png](auditoria/nova-demanda-manual.png) | Captura real, inspecionada, formulário com aviso de ausência de IA |
| [assistente-indisponivel.png](auditoria/assistente-indisponivel.png) | Captura real, inspecionada, serviço indisponível; não simula conversa |
| [carga/](carga/) | JTL real:200 consultas, zero erros, p95=10ms; SQLite/JDBC desktop, não UI Android |
| [falha da atualização OWASP](seguranca/owasp-atualizacao-falhou.txt) | NVD indisponível sem chave válida; scanner NÃO concluído |

Lint:zero erros/18 avisos; builds Debug/AndroidTest e gate central aprovados. Relatórios HTML completos ficam em app/build/reports e nos artefatos CI. [Estratégia](../estrategia_testes.md), [carga reproduzível](../../tests/non-functional/README.md) e [segurança](seguranca-estatica.md).

## Evidências anteriores preservadas

[UI/acessibilidade](ui-acessibilidade.md), [ícone/splash](app-icon-splash.md), [capturas de cadastro/cancelamento](cadastro-cancelamento/) e [retenção](retencao-demandas.md) registram etapas anteriores. Seus números de testes e hashes não são os atuais. Capturas históricas permanecem em [ui-captures/](ui-captures/); não são novas medições de acessibilidade.

As evidências abaixo preservam a validação histórica de28/11/2026.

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
