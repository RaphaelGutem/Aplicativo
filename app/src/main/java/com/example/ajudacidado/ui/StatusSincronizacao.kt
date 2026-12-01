package com.example.ajudacidado.ui

import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.combine

/** Estado do agendador real, inclusive retry de consulta sem envios na outbox. */
@Composable fun StatusSincronizacao(uid: String) {
    val context = LocalContext.current
    val fluxo = remember(context, uid) {
        val manager = WorkManager.getInstance(context)
        combine(manager.getWorkInfosForUniqueWorkFlow("sync-agora-$uid"),
            manager.getWorkInfosForUniqueWorkFlow("sync-periodica-$uid")) { imediata, periodica ->
            val todas = imediata + periodica
            todas.firstOrNull { it.state == WorkInfo.State.RUNNING }
                ?: todas.firstOrNull { it.runAttemptCount > 0 && !it.state.isFinished }
                ?: imediata.firstOrNull() ?: periodica.firstOrNull()
        }
    }
    val trabalho by fluxo.collectAsState(initial = null)
    val atual = trabalho
    val texto = when {
        atual == null -> "Ainda não há execução registrada para esta conta."
        atual.state == WorkInfo.State.RUNNING -> "Sincronização em andamento."
        !atual.state.isFinished && atual.runAttemptCount > 0 -> "Nova tentativa pendente após falha. Verifique conexão, sessão e configuração do Firebase."
        atual.state == WorkInfo.State.SUCCEEDED -> "Execução concluída. Confira pendências e conflitos abaixo."
        atual.state == WorkInfo.State.FAILED -> "A execução falhou. Seus envios locais continuam pendentes."
        atual.state == WorkInfo.State.CANCELLED -> "Execução cancelada. Sincronize novamente quando necessário."
        else -> "Sincronização agendada; aguardando condições de execução."
    }
    Text(texto)
}
