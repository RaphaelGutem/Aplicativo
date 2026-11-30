# Autenticação e sincronização por conta

## Auditoria anterior às alterações

Base: main `351a68f`, após a PR24. Branch de implementação: `feat/firebase-auth-sync`. README e .gitignore já tinham alterações locais e foram preservados; README não integra esta tarefa sem revisão específica.

O aplicativo usa Kotlin/Compose/Material3, navegação por estado na MainActivity, ViewModels/Use Cases/Repository, Room com schema4 e migrações 1→2→3→4. O banco contém demandas sem proprietário e um perfil local. Não existem Firebase, sessão autenticada, edição de perfil remoto ou sincronização. Login e redefinição são demonstrativos. Criação, listagem/busca/filtros/detalhes, cancelamento confirmado e retenção de 24 h estão implementados; não existe edição/exclusão manual de demandas na UI. Chat tem cliente HTTPS preparado, sem backend/provedor. Há 60 unitários e 23 instrumentados registrados, JaCoCo e CI. O pipeline pós-merge apresentou falha de foco em Espresso, sem comprovação de falha de negócio.

O solicitante confirmou que **não existe projeto Firebase**. A integração foi implementada com SDKs reais e validada contra emuladores oficiais. Criar o projeto Spark, habilitar Email/Senha, criar Firestore e publicar regras continuam ações externas; não se anuncia acesso a uma nuvem inexistente.

## Decisões de preservação

- Manter tabelas legadas sem presumir proprietário; novas tabelas por conta usam chave composta UID/ID. Isso também impede colisão de IDs entre contas no Room.
- Associar dados legados somente mediante confirmação explícita; cópia e retirada do conjunto sem dono ocorrem na mesma transação, junto à fila persistente. Falha desfaz a transação.
- Room é a fonte da UI. Operação local e outbox são atômicas; logout não apaga dados ou fila. Worker usa UID imutável e confere a sessão antes de comunicar com a nuvem.
- Firestore em users/{uid}/demands/{id}, sem copiar perfil/senha. Nome/e-mail ficam no Firebase Authentication. Nenhuma senha no Room/Firestore.
- Transações remotas verificam versão e identificador de mutação. Conflitos ficam explícitos; versões pendentes não são sobrescritas silenciosamente.
- Exclusão remove o relato do Room e o conteúdo da nuvem, preservando tombstone mínimo de sincronização para impedir ressurreição por dispositivo antigo.
- Configuração pública Android não equivale a chave privada de servidor. Não usar Admin SDK, conta de serviço, SMS, Functions ou cobrança obrigatória.

## Implementação e isolamento

- Firebase BoM **34.4.0**, módulos principais firebase-auth/firebase-firestore e kotlinx-coroutines-play-services 1.9.0. BoM 35.2.0 foi tentado e rejeitado pelo compilador por metadados Kotlin 2.4; manter o compilador 2.2 existente foi a opção conservadora.
- ContaUseCases valida/normaliza nome/e-mail e senha/confirmar (6..4096 caracteres; o Firebase também aplica a política configurada). AuthRepository expõe sessão. FirebaseAuthRepository cria/autentica, redefine senha e atualiza nome via SDK; não existe fallback de login simulado.
- Sessão persistida pelo SDK. Senhas ficam apenas nos campos/chamadas em memória: não são gravadas no Room, Firestore, logs ou configuração. Nome/e-mail são mantidos no Authentication; não há cópia redundante em users/{uid}.
- MainActivity abre AppAutenticado. UID delimita a composição, ViewModelStore e Repository. Logout encerra Firebase, cancela trabalho da conta e remove estado visual, sem apagar banco/fila/nuvem. Respostas tardias de autenticação não podem reabrir sessão encerrada.
- Room **schema5** adiciona demandas_conta e sync_pendencias, ambas com chave composta (ownerUid,id). Mesmos IDs de UIDs diferentes não colidem. Tabelas demandas/cidadaos legadas e colunas originais são preservadas. Migração 4→5 não associa UID nem apaga registros.
- No Perfil, o usuário revisa e seleciona individualmente os relatos sem dono e confirma a conta de destino. A associação, remoção do conjunto sem dono e criação da fila são atômicas. IDs existentes na conta abortam a transação; dados permanecem recuperáveis. Relatos já associados não são oferecidos a outra conta.
- UI segue Room. Registro/atualização/cancelamento/exclusão escrevem localmente junto à outbox em transação. Firestore mantém cache somente em memória; a fila durável é Room. O formulário manual e o cliente de IA anterior permanecem; a IA continua sem provedor.

## Protocolo de sincronização

Coleção: users/{uid}/demands/{id}. Documento contém id, ownerUid, versao, mutacao, atualizadoEm (timestamp do servidor), excluida e dados. Dados preservam título/descrição/categoria/prioridade/status/localização/criação/data do estado. Checkpoints monotônicos/boot são locais ao dispositivo e não são copiados entre dispositivos.

1. Salvar localmente gera mutação UUID e registra a versão remota conhecida.
2. Worker envia somente o UID autenticado que originou a fila. Operações repetidas com a mesma mutação não incrementam a versão nem duplicam o documento.
3. Transação Firestore compara a versão conhecida. Alteração concorrente gera conflito persistido, sem substituir a edição local.
4. Ack confere a mutação local. Edição feita durante envio continua pendente e avança sua versão-base; ack antigo não limpa uma edição posterior.
5. Leitura usa Source.SERVER e aplica documentos da própria conta. Ausência na consulta nunca significa exclusão.
6. Conflitos mostram as versões local/remota e exigem decisão confirmada no Perfil. Usar nuvem descarta explicitamente a alteração local; manter local reenvia contra a versão revisada. Exclusão/estado terminal remoto podem exigir uma cópia com ID novo, preservando o histórico.
7. Exclusão remove o relato do Room e o conteúdo dados do Firestore. Um tombstone protegido com ID/UID/versão/mutação/timestamp permanece na nuvem para impedir ressurreição por cliente antigo. Hard delete remoto é negado pelas regras. Não é eliminação de todos os metadados da conta.

WorkManager: trabalho imediato único por UID, restrição de rede, backoff exponencial e periódico de 15 minutos como recuperação. Login/abertura, alterações e Sincronizar agora disparam trabalho. Logout cancela a agenda da conta; fila é preservada para próximo login. Android pode atrasar execução; não há garantia de atualização instantânea entre aparelhos. O Perfil observa o WorkInfo real para distinguir execução, agendamento e nova tentativa, além das contagens Room de pendências/falhas/conflitos. Falha do agendador após um commit local não transforma um registro salvo em erro de cadastro: a outbox permanece recuperável na próxima abertura/sincronização.

A limpeza local de 24 h continua sem depender da rede ou da tela e percorre contas locais. Conteúdo expirado é removido da tabela de demandas e a exclusão é enfileirada no UID original. Nuvem exige conexão e sessão daquela conta; não se usa TTL pago ou Functions. Uma cópia **remota conflitante** pode permanecer na pendência até resolução explícita; ela não é sobrescrita silenciosamente. Não apagar tombstones manualmente: isso invalida a proteção contra ressurreição. Retenção usa o relógio/checkpoints conservadores anteriores; um novo dispositivo inicia checkpoints próprios.

## Segurança

[firestore.rules](../firestore.rules) exige request.auth.uid igual ao UID do caminho, proprietário/ID imutáveis, tipos/campos permitidos, versão incremental, timestamp do servidor e estados válidos. Só permite manter estado ou cancelar um ativo; não reabre terminal. A data do estado não pode ser renovada sem transição; a criação original também é imutável. Perfis Firestore e acessos não previstos são negados. Campo senha é rejeitado pelo contrato.

Configuração ausente mantém login/cadastro indisponíveis com aviso; não concede acesso demonstrativo. Em release, emuladores estão desabilitados e cleartext permanece bloqueado. Debug permite HTTP **somente** em 10.0.2.2/127.0.0.1/localhost para os serviços locais. Não há trust manager permissivo, chave de servidor ou Admin SDK.

O SDK controla os tokens de sessão no armazenamento interno. Room mantém relatos por UID e backup desabilitado, sem criptografia própria do banco. Isolamento lógico não mitiga um aparelho comprometido; usar dados de teste enquanto política de privacidade/retencão de perfil não estiver definida.

## Configuração externa necessária - Firebase Console

O solicitante confirmou que não possui projeto. Estas etapas não foram executadas em nuvem:

1. Criar projeto no Firebase Console no plano **Spark**, sem vincular faturamento. Analytics não é necessário.
2. Cadastrar app Android com package com.example.ajudacidado.
3. Authentication → Sign-in method: habilitar **Email/Password**. Não habilitar SMS. Conferir política de senha e templates/idioma do e-mail de redefinição; manter proteção contra enumeração.
4. Criar Cloud Firestore **Standard**, banco (default), escolher região conscientemente e iniciar com acesso negado. Publicar o conteúdo de firestore.rules na aba Rules antes de testar clientes. Não usar regras abertas de teste.
5. Obter a configuração **pública** do app Android. Os campos project_info.project_id, client.client_info.mobilesdk_app_id e client.api_key.current_key do cliente Android correspondente são usados como firebase.projectId, firebase.appId e firebase.apiKey. Essa chave cliente Firebase não é chave privada/Admin nem segredo do provedor de IA.
6. Informar essas propriedades por Gradle -P ou no gradle.properties **do usuário**; não precisa alterar .gitignore, versionar google-services.json ou instalar plugin Google Services. FirebaseOptions inicializa o SDK com esses valores.
7. Compilar/instalar, criar duas contas de teste e confirmar isolamento, regras e sincronização nos aparelhos. Emuladores locais não comprovam regras publicadas nem entrega de e-mail real.

Exemplo com placeholders, a substituir pelos valores públicos do projeto:

```powershell
.\gradlew.bat assembleDebug '-Pfirebase.projectId=SEU_PROJECT_ID' '-Pfirebase.appId=SEU_ANDROID_APP_ID' '-Pfirebase.apiKey=SUA_CHAVE_CLIENTE_PUBLICA'
```

Alternativa de implantação das regras, depois de autenticar a CLI com acesso ao projeto: firebase deploy --only firestore:rules --project SEU_PROJECT_ID. Publicação remota depende do responsável pelo projeto; não houve deploy nesta tarefa.

## Spark e limites

Fontes oficiais consultadas em 30/11/2026: [SDK/Auth Android](https://firebase.google.com/docs/auth/android/password-auth), [Firestore/transações](https://firebase.google.com/docs/firestore/manage-data/transactions), [quotas Firestore](https://firebase.google.com/docs/firestore/quotas) e [limites Auth](https://firebase.google.com/docs/auth/limits).

Firestore gratuito: uma base por projeto, 1 GiB, 50.000 leituras/dia, 20.000 escritas/dia, 20.000 exclusões/dia e 10 GiB/mês de saída. Não se usa TTL, backup/PITR ou recursos que exigem faturamento. Reset de senha Spark: 150 e-mails/dia; criação de contas tem proteção por IP (100/hora). Limites podem mudar e requerem monitoramento no Console.

A sincronização atual consulta a coleção da conta inteira a cada ciclo; leituras crescem com número de documentos, dispositivos e sincronizações manuais. Tombstones também ocupam espaço. Este é um MVP, sem promessa de escala ilimitada. No Spark, esgotar quota exige aguardar/ajustar uso; a implementação não ativa cobrança nem faz upgrade.

## Executar validação local real

Requer Node compatível com Firebase CLI 15.37.0, Java 21 para emuladores, Android SDK/emulador e Gradle. Ferramentas são instaladas em build; não são dependências do aplicativo.

```powershell
npm.cmd install --prefix build/firebase-tools firebase-tools@15.37.0 --no-audit --no-fund
.\build\firebase-tools\node_modules\.bin\firebase.cmd emulators:exec --project demo-voz-cidada --only auth,firestore ".\gradlew.bat connectedDebugAndroidTest"
```

Para abrir o aplicativo com os serviços locais já iniciados, compilar debug com -Pfirebase.emulators=true. O host 10.0.2.2 aponta para a máquina do emulador Android. Esse modo é fixado ao projeto demo-voz-cidada e não existe no release; não é configuração de produção.

CI foi ajustada para iniciar Auth/Firestore emulators junto à instrumentação, com Java 21 e CLI fixada. Também mantém a tela do emulador acordada para reduzir falhas de foco de janela observadas na main. Nenhuma execução remota desta branch é alegada sem push/verificação.

## Testes e evidências

Validação local desta branch, registrada em [evidências Firebase](evidencias/firebase/README.md):

| Verificação | Resultado real |
|---|---|
| testDebugUnitTest | **91 aprovados**, zero falhas, erros ou skips |
| lintDebug | **0 erros, 24 avisos**, sem supressões novas para aprovar |
| assembleDebug e assembleDebugAndroidTest | **BUILD SUCCESSFUL** |
| Instrumentação ADB/AndroidJUnitRunner | **36 aprovados**, Android 17/API 37; Auth/Firestore oficiais locais |
| JaCoCo LINE central | **350/490 = 71,43%**; checkCoreCoverage de 70% aprovado |
| JaCoCo LINE global | **377/2624 = 14,37%**; não equivale à cobertura central |
| Workflow YAML | Parse local válido; execução remota da branch não realizada |

O escopo/filtros do gate central foram preservados. O novo código aumentou o denominador; a cobertura unitária não incorpora a instrumentação de ReplicaRoom/Firebase/UI. Portanto os 93,05% da PR24 são **históricos**, não o resultado desta implementação. Relatórios XML e logs reais estão no diretório de evidências; HTML completo fica em app/build/reports.

Classes novas: ContaUseCasesTest, ContaViewModelTest, DemandaContaRepositoryTest, SincronizarDemandasUseCaseTest e LimpezaUseCaseTest; FirebaseContaInstrumentedTest, ReplicaRoomInstrumentedTest e AppContaUiTest. Os testes incluem validação, erros, sessão persistida pelo SDK, nome, reset genérico, migração 4→5, associação explícita/rollback, isolamento de UID, outbox, ack concorrente, retry/idempotência, conflitos e exclusão sem ressurreição. As regras foram exercitadas por clientes autenticados e anônimo, incluindo negação de acesso cruzado, troca de proprietário, campos indevidos, versão inválida e renovação indevida da data do estado.

Os 23 testes históricos permanecem. A navegação demonstrativa anterior foi movida para FluxoLegadoFixture no **source set androidTest**, para manter suas regressões sem oferecer bypass de autenticação no aplicativo publicado. Não se apresentam esses testes históricos como prova dos novos fluxos Firebase; os novos testes usam a navegação de produção e/ou SDKs reais.

Na interface real do emulador foram executados cadastro, perfil/alteração de nome, registro pelo formulário, sincronização, force-stop/reabertura com sessão preservada, registro e reabertura **sem rede**, reconexão com envio automático, cancelamento confirmado, exclusão confirmada, logout e solicitação de redefinição. São dados sintéticos de teste; não representam participantes de elicitação. Capturas e verificação dos documentos locais estão indexadas nas evidências. Atualização de conteúdo é coberta no Repository/Firestore; não foi inventada uma tela de edição de texto que não existia no MVP.

O APK final padrão está em app/build/outputs/apk/debug/app-debug.apk, **sem projeto Firebase e sem emuladores habilitados**. As capturas do fluxo autenticado usam uma compilação debug temporária com firebase.emulators=true. Nenhuma regra foi implantada remotamente, nenhum e-mail real foi entregue e nenhuma cobrança foi ativada.

Pendências externas: projeto/serviço publicado, regras implantadas, configuração pública válida e entrega real de e-mail. Testes com dois arquivos Room e dois clientes Firebase locais equivalem a instalações isoladas em teste, não a dois aparelhos físicos nem a nuvem de produção. CI remota depende de publicação autorizada da branch. TalkBack, medição de latência da UI, coleta com usuários e scanner completo de vulnerabilidades continuam pendentes; esta integração não resolve nem substitui essas verificações.
