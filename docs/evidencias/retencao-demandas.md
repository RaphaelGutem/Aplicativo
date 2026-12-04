# Retenção de demandas canceladas e recusadas

## Regra e implementação

A base `dd4b04f` possuía cancelamento persistente, mas não data do estado, Worker ou limpeza automática. A versão Room 4 acrescenta `dataAlteracaoStatus`, tempo acumulado de retenção, último `elapsedRealtime` e `BOOT_COUNT`. A migração 3→4 só adiciona colunas; preserva demandas e perfil e mantém a cadeia de migrações anterior.

- Apenas `CANCELADA` e `RECUSADA` são candidatas. Menos de 24 horas não permite exclusão; o limite é inclusivo (`>= 86.400.000 ms`). Outros estados, inclusive `CONCLUIDA`, permanecem.
- Cancelar atualiza status, data e marcadores de forma atômica. No Repository, gravar um estado diferente reinicia os marcadores; gravar o mesmo estado preserva a data e o progresso. Não se usa `dataCriacao` para expiração.
- Antes de excluir, uma transação compara o registro completo com o snapshot avaliado. Se estado, data ou conteúdo mudaram, a decisão antiga é descartada. Repetições não duplicam tempo nem excluem estados não elegíveis.
- `LimpezaDemandasWorker` usa o caso de uso/Repository; falhas solicitam retry e cancelamento de coroutine é propagado. Trabalhos únicos com `KEEP`: periódico de 15 minutos e imediato na abertura do processo. As consultas do Repository também limpam expiradas antes de retornar dados.
- A recusa continua sem interface administrativa. A regra se aplica a registros nesse estado sem introduzir um novo fluxo de administração.
- A confirmação e os detalhes informam a exclusão permanente após a janela, preservando o design existente.

## Relógio, reinicialização e dados legados

A exclusão exige tanto 24 horas desde a data UTC do estado quanto 24 horas de tempo monotônico verificável. Adiantar o relógio civil não antecipa o prazo; atrasá-lo pode postergar a exclusão. Checkpoints são persistidos no próprio registro. No mesmo boot, fechar/reabrir o processo não perde o intervalo, pois `elapsedRealtime` inclui suspensão e independe da tela.

Após reboot, conserva-se o progresso já persistido e acrescenta-se somente tempo verificável da inicialização atual. O período desligado e o trecho do boot anterior sem checkpoint são ignorados; portanto, podem ocorrer atrasos além das 24 horas civis. Se `BOOT_COUNT` não puder ser lido, não se credita tempo incerto. Esta escolha conservadora evita exclusão antecipada sem inventar uma fonte de horário confiável, ausente no MVP offline.

Demandas legadas sem data de entrada no estado recebem a data da primeira observação e uma janela completa. Isso não é uma reconstrução da data histórica. Estados ativos e perfis são preservados.

O Android pode adiar trabalho periódico por Doze e outras restrições. Encerrar a tela/processo normalmente não cancela o trabalho persistido. Um force-stop impede execução em segundo plano até reabrir o app; não há garantia de exclusão exatamente no segundo em que o prazo vence. A UI recarrega os dados ao navegar, sem timer ou observação contínua adicionada nesta tarefa.

## Verificação

Execução local em 30/11/2026, branch `codex/expiracao-demandas`:

| Verificação | Resultado real |
|---|---|
| `testDebugUnitTest` | 47 testes, zero falhas/erros; inclui 10 testes da política de retenção |
| `lintDebug` | Sucesso, zero erros e 19 avisos |
| `assembleDebug` / `assembleDebugAndroidTest` | Sucesso |
| Instrumentação via runner ADB | `OK (16 tests)` em 28,872 s; inclui 7 testes novos de Room/Repository/Worker |
| `git diff --check` | Sem erros |
| App instalado no Pixel_9_Pro, Android 17 / API 37 | Upgrade sem limpeza de dados, demanda previamente cancelada preservada e aviso de exclusão exibido/inspecionado |
| Agendamento real | `dumpsys jobscheduler` mostrou `LimpezaDemandasWorker` registrado em `SystemJobService`; `BOOT_COUNT` retornou 1 |

Os testes exercitam Cancelada/Recusada em 24h−1ms, exatamente 24h e além do limite; todos os outros estados; criação antiga com cancelamento recente; transição para outro estado, reinício do prazo e regravação do mesmo estado; checkpoint repetido; adiantamento/atraso do relógio; reboot simulado e valores extremos. Os testes Room confirmam exclusão permanente após fechar/reabrir, preservação do perfil/legados na migração e descarte de decisão antiga após mudança concorrente. O Worker foi executado com Repository/Room de teste, incluindo repetição, falha com retry e cancelamento da coroutine.

Não foi esperado um período real de 24 horas nem reiniciado fisicamente o emulador. Esses cenários usam relógio injetado e bancos isolados, sem alterar o relógio do dispositivo ou remover seus dados reais. O registro no JobScheduler comprova o agendamento, sem alegar uma observação de 24 horas do serviço em produção. Não foi feita nova medição de cobertura, CI remoto ou teste com usuários.

Artefatos versionados: [saída da instrumentação](retencao-demandas/instrumentacao.txt), [agendamento observado](retencao-demandas/agendamento.txt) e [captura real dos detalhes](retencao-demandas/detalhes.png). Log Gradle local: `build/expiracao-validacao.txt`; relatórios XML unitários e lint: `app/build/` (ignorados no Git).

## Referências de plataforma

- [WorkManager 2.12.0](https://developer.android.com/jetpack/androidx/releases/work).
- [PeriodicWorkRequest: execução periódica flexível](https://developer.android.com/reference/androidx/work/PeriodicWorkRequest).
- [SystemClock.elapsedRealtime](https://developer.android.com/reference/android/os/SystemClock#elapsedRealtime()).
- [Settings.Global.BOOT_COUNT](https://developer.android.com/reference/android/provider/Settings.Global#BOOT_COUNT).
- [Teste de CoroutineWorker](https://developer.android.com/develop/background-work/background-tasks/testing/persistent/worker-impl).
