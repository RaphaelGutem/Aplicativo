package com.example.ajudacidado.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.ajudacidado.data.local.DatabaseProvider
import com.example.ajudacidado.data.repository.DemandaRepositoryImpl
import com.example.ajudacidado.data.time.RelogioAndroid
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.usecase.LimparDemandasExpiradasUseCase
import kotlinx.coroutines.CancellationException

class LimpezaDemandasWorker(
    context: Context,
    parameters: WorkerParameters,
    private val repository: DemandaRepository,
    private val replica: com.example.ajudacidado.data.repository.ReplicaRoom? = null
) : CoroutineWorker(context, parameters) {
    constructor(context: Context, parameters: WorkerParameters) : this(
        context, parameters,
        DemandaRepositoryImpl(DatabaseProvider.getDatabase(context).demandaDao(), RelogioAndroid(context)),
        com.example.ajudacidado.data.repository.ReplicaRoom(DatabaseProvider.getDatabase(context), RelogioAndroid(context))
    )

    override suspend fun doWork(): Result = try {
        Result.success(workDataOf("excluidas" to (LimparDemandasExpiradasUseCase(repository)() + (replica?.limparTodas() ?: 0))))
    } catch (exception: CancellationException) {
        throw exception
    } catch (_: Exception) {
        Result.retry()
    }
}
