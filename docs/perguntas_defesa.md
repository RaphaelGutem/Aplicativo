# Perguntas de defesa e respostas fundamentadas

**Por que Kotlin e Coroutines?** Kotlin reduz boilerplate e as coroutines permitem chamar Repository/Room de forma suspensa sem bloquear a interface.

**Por que Jetpack Compose?** As telas são composables declarativos; o estado de campos é observado e a UI é recomposta conforme o estado muda.

**Como MVVM foi aplicado?** As telas enviam eventos ao `DemandaViewModel`, que coordena casos de uso e Repository. A UI não acessa Room diretamente.

**Qual o papel do Repository?** `DemandaRepository` é o contrato de domínio; `DemandaRepositoryImpl` converte modelo de domínio em entidade Room e desacopla o caso de uso da fonte de dados.

**Como Room preserva dados?** `DemandaEntity`, `DemandaDao` e `AppDatabase` armazenam a demanda localmente. A migração explícita 1→2 preserva bancos criados pela versão anterior, cujo esquema é igual.

**Como erros são tratados?** O ViewModel captura falhas do Repository, preserva cancelamento de coroutine e informa falha ao cadastro, evitando crash da interface.

**Quais testes existem?** A última validação registrada aprovou 25 unitários de modelos, validação, registro, Repository, ViewModel e factory e cinco instrumentados: um DAO Room in-memory, um de contexto e três de UI Compose.

**Há testes de UI?** Sim: três testes instrumentados verificam Login/Perfil/Sair, Redefinição demonstrativa e vazio/cadastro/detalhes/retorno, usando Repository fake. O fluxo real com Room também foi verificado por ADB. Busca/filtros não possuem teste Compose específico.

**A cobertura ultrapassou 70%?** Na última medição JaCoCo registrada, os serviços centrais tiveram 89/94 linhas (94,68%). O relatório global teve 98/866 (11,32%), incluindo UI/tema e código gerado. São escopos diferentes; não significa 94,68% do app inteiro. A cobertura não foi recalculada após as novas telas.

**Houve elicitação com usuários?** Foram preparados teste moderado, questionário e modelos anônimos. Não houve coleta real nem resultados; as personas continuam hipóteses.

**Como o Git foi usado?** As entregas foram isoladas em branches e integradas por revisão. Esta consolidação documental parte da main `3d58516` na branch `docs/fechamento-academico`, sem incorporar recursos antigos de cadastro/limpeza e sem push ou merge automático.

**O que faz a CI?** O GitHub Actions executa `testDebugUnitTest`, `lintDebug` e `assembleDebug` em main e pull requests para main. Instrumentados e segurança não integram o workflow atual.

**Quais limitações permanecem?** Login, Perfil e Redefinição são demonstrativos; não há backend, sincronização, conta persistida ou cancelamento. Há avaliação básica de UI e inspeção estática de segurança, mas não coleta com usuários, teste manual com TalkBack ou scanner de vulnerabilidades. Room não usa criptografia de banco e os resultados não constituem certificação de segurança/acessibilidade.
