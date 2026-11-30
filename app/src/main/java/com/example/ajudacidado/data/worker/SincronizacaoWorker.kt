package com.example.ajudacidado.data.worker

import android.content.Context
import androidx.work.*
import com.example.ajudacidado.VozCidadaApplication
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

object AgendadorSincronizacao {
    private fun restricoes() = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    fun agora(context: Context, uid: String) {
        WorkManager.getInstance(context).enqueueUniqueWork("sync-agora-$uid", ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<SincronizacaoWorker>().setInputData(workDataOf("uid" to uid))
                .setConstraints(restricoes()).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .addTag("sync-$uid").build())
    }
    fun iniciar(context: Context, uid: String) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("sync-periodica-$uid", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<SincronizacaoWorker>(15, TimeUnit.MINUTES).setInputData(workDataOf("uid" to uid))
                .setConstraints(restricoes()).addTag("sync-$uid").build())
        agora(context, uid)
    }
    fun parar(context: Context, uid: String) { WorkManager.getInstance(context).cancelAllWorkByTag("sync-$uid") }
}
class SincronizacaoWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val uid = inputData.getString("uid") ?: return Result.failure()
        val grafo = (applicationContext as VozCidadaApplication).contas
        if (grafo.auth.usuario.value?.uid != uid) return Result.success()
        return try {
            grafo.replica.limpar(uid)
            if (grafo.sincronizar(uid) && grafo.replica.pendentes(uid).isEmpty()) Result.success() else Result.retry()
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { Result.retry() }
    }
}
