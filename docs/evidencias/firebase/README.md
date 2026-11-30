# Firebase — evidências locais

Branch `feat/firebase-auth-sync`, baseada na main `351a68f` (PR24), validação em 30/11/2026. Não existe projeto Firebase do solicitante. Todas as operações de conta/nuvem desta pasta usam **Firebase Emulator Suite**, projeto `demo-voz-cidada`, SDKs Android reais, Auth 9099 e Firestore 8080. Não são evidências de serviços publicados nem de entrega de e-mail real.

Código validado registrado no commit local `f2eae99`; o commit documental posterior não modifica código ou APK.

## Resultados automatizados

| Evidência | Resultado |
|---|---|
| [Gradle](gradle-validacao.txt) e [JUnit XML](unitarios/) |91 unitários, zero falhas/erros/skips; testDebugUnitTest, lintDebug, assembleDebug, assembleDebugAndroidTest e relatórios/gate aprovados |
| [Instrumentação](instrumentacao.txt) |`OK (36 tests)`, 115,619 s, Android 17/API 37, emulator-5554; runner ADB direto |
| [JaCoCo central](cobertura-central.xml) |LINE 350/490=**71,43%**, gate mínimo 70% aprovado |
| [JaCoCo global](cobertura-global.xml) |LINE 377/2624=**14,37%**, somente execução unitária |
| [Lint XML](lint-debug.xml) |0 erros,24 avisos; não foram suprimidos para aprovar |
| [Métricas extraídas](metricas.json) |Contagens por classe, numeradores/denominadores, APK/hash e parse YAML local |

Dos 36 instrumentados, 23 são regressões anteriores e 13 são novos: 7 de Room/replica/migração, 4 de SDKs Auth/Firestore/regras e 2 de UI. Os testes de UI usam AuthFake identificado para estados determinísticos e Room real; os 4 testes Firebase usam SDKs reais, clientes/contas isolados e regras do arquivo [firestore.rules](../../../firestore.rules). Dois clientes Firebase e dois arquivos Room representam instalações independentes em teste, sem alegar dois aparelhos físicos. Nenhum teste anterior foi excluído.

A cobertura central da base PR24 (93,05%) permanece em [auditoria](../auditoria/metricas.json), como dado histórico. O novo código ampliou o denominador sem alterar os filtros do gate. Integrações Room/Firebase/UI não são somadas à cobertura unitária.

O YAML foi interpretado localmente; não houve execução GitHub Actions desta branch. Os jobs instrumentados agora iniciam Auth/Firestore com CLI 15.37.0/Java 21. Reprodução e configuração pública estão em [autenticação/sincronização](../../firebase-autenticacao-sync.md).

## Fluxo executado na interface real

Capturas sem edição, obtidas com ADB no emulador Android. Nome/e-mail/relatos são entradas sintéticas para teste local. O aviso de ambiente local é parte do aplicativo debug. As imagens registram a execução, inclusive etapas anteriores a pequenos ajustes finais de insets e texto do agendador; não são mockups nem prova de medição de acessibilidade.

| Captura | Ação/observação |
|---|---|
| [01](01-configuracao-pendente.png) |APK padrão sem Firebase mostra configuração pendente; login não concede acesso simulado |
| [02](02-login-emuladores.png), [03](03-cadastro-preenchido.png), [04](04-home-autenticada.png) |Login/cadastro por SDK real no Auth local e entrada na Home |
| [05](05-perfil-conta.png), [06](06-perfil-atualizado.png) |Dados do Authentication, edição do nome e feedback; demandas legadas não são associadas automaticamente |
| [07](07-demanda-formulario.png), [08](08-listagem-sincronizada.png), [10](10-detalhes.png) |Formulário tradicional, registro Room/Firestore local, listagem e detalhes |
| [09](09-persistencia-apos-reabrir.png) |Force-stop/reabertura preservou sessão e demanda |
| [11](11-registro-offline.png), [12](12-offline-apos-reabrir.png) |Wi-Fi/dados móveis desligados: novo relato salvo e presente após force-stop/reabertura sem rede |
| [13](13-sincronizacao-apos-reconectar.png) |Rede restaurada, envio automático; Perfil com 0 pendências/falhas/conflitos naquele momento |
| [14](14-confirmacao-cancelamento.png), [15](15-cancelamento-conta.png) |Confirmação e estado CANCELADA persistido |
| [16](16-exclusao-conta.png) |Exclusão confirmada retirou o primeiro relato, preservando o criado offline |
| [17](17-logout.png), [18](18-recuperacao-generica.png) |Logout retorna ao login; solicitação real ao Auth local com mensagem genérica, sem entrega de e-mail real |

[fluxo-ui-local.json](fluxo-ui-local.json) registra UID/IDs/versionamento observados no Firestore local: criação versão 1, dois relatos após reconexão e tombstone versão 3 sem conteúdo após cancelar/excluir. A leitura REST administrativa de verificação é **apenas local**, não prova autorização. A autorização é verificada pelos testes SDK com credenciais dos próprios usuários/anônimo.

Não houve limpeza de dados/desinstalação do aplicativo. As 4 demandas legadas visíveis no dispositivo foram preservadas, sem associação automática. Testes instrumentados usam bancos/contas próprios. Wi-Fi e dados móveis foram restaurados ao estado anterior após o teste offline. O APK padrão final foi recompilado/reinstalado sem modo emuladores; o APK/hash em metricas.json corresponde a essa versão, não à compilação temporária das capturas autenticadas.

## Limites e ações externas

- Criar projeto Spark, habilitar Email/Senha e Firestore, publicar regras e fornecer a configuração **pública** Android; instruções exatas no documento de integração.
- Validar nuvem publicada, entrega de recuperação de senha, quotas e dois aparelhos reais. Emuladores não comprovam esses itens.
- Exclusão remove o relato e mantém tombstone mínimo para impedir ressurreição. Conflitos exigem escolha explícita; fila não é transferida ao trocar conta.
- Room não tem criptografia própria. Não foram executados scanner completo, TalkBack, latência de UI ou coleta de usuários nesta etapa.
- Branch não foi enviada nem PR criada, respeitando a restrição de não fazer push sem autorização. Nenhum merge foi feito.
