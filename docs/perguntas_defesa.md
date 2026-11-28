# Perguntas de defesa e respostas fundamentadas

**Por que Kotlin e Coroutines?** Kotlin reduz boilerplate e as coroutines permitem chamar Repository/Room de forma suspensa sem bloquear a interface.

**Por que Jetpack Compose?** As telas são composables declarativos; o estado de campos é observado e a UI é recomposta conforme o estado muda.

**Como MVVM foi aplicado?** As telas enviam eventos ao `DemandaViewModel`, que coordena casos de uso e Repository. A UI não acessa Room diretamente.

**Qual o papel do Repository?** `DemandaRepository` é o contrato de domínio; `DemandaRepositoryImpl` converte modelo de domínio em entidade Room e desacopla o caso de uso da fonte de dados.

**Como Room preserva dados?** `DemandaEntity`, `DemandaDao` e `AppDatabase` armazenam a demanda localmente. A migração explícita 1→2 preserva bancos criados pela versão anterior, cujo esquema é igual.

**Como erros são tratados?** O ViewModel captura falhas do Repository, preserva cancelamento de coroutine e informa falha ao cadastro, evitando crash da interface.

**Quais testes existem?** Há 20 testes unitários de modelos, validação, registro, Repository e ViewModel. No emulador foram executados dois instrumentados, incluindo o DAO Room in-memory.

**Há testes de UI?** Ainda não. As dependências existem, mas a lacuna é declarada como limitação do MVP.

**Como o Git foi usado?** Funcionalidades foram desenvolvidas em branches; esta entrega usa `feat/finalizacao-academica`, baseada na estabilização, sem merge direto na main.

**O que faz a CI?** O GitHub Actions executa `testDebugUnitTest`, `lintDebug` e `assembleDebug` em main e pull requests para main. Instrumentados e segurança não integram o workflow atual.

**Quais limitações permanecem?** Login não é autenticação real; não há backend, sincronização, conta persistida, cancelamento, acessibilidade avaliada, cobertura medida ou análise de segurança executada.
