package com.example.ajudacidado.data.worker

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object AgendadorLimpeza {
    const val PERIODICA = "limpeza-demandas-periodica"
    const val ABERTURA = "limpeza-demandas-abertura"

    fun agendar(context: Context) {
        val manager = WorkManager.getInstance(context)
        manager.enqueueUniquePeriodicWork(PERIODICA, ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<LimpezaDemandasWorker>(15, TimeUnit.MINUTES).build())
        manager.enqueueUniqueWork(ABERTURA, ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<LimpezaDemandasWorker>().build())
    }
}
