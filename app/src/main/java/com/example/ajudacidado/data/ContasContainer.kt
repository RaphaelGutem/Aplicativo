package com.example.ajudacidado.data

import android.content.Context
import com.example.ajudacidado.data.local.DatabaseProvider
import com.example.ajudacidado.data.remote.*
import com.example.ajudacidado.data.repository.*
import com.example.ajudacidado.data.time.RelogioAndroid
import com.example.ajudacidado.data.worker.AgendadorSincronizacao
import com.example.ajudacidado.domain.usecase.SincronizarDemandasUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ContasContainer(private val context: Context) {
    private val firebase = FirebaseServicos(context)
    val auth = FirebaseAuthRepository(firebase.auth)
    val replica = ReplicaRoom(DatabaseProvider.getDatabase(context), RelogioAndroid(context))
    private val remoto = firebase.firestore?.let { FirestoreDemandas(it, requireNotNull(firebase.auth)) }
    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    init {
        scope.launch {
            var anterior: String? = null
            auth.usuario.map { it?.uid }.distinctUntilChanged().collect { uid ->
                anterior?.takeIf { it != uid }?.let { AgendadorSincronizacao.parar(context, it) }
                if (uid != null) AgendadorSincronizacao.iniciar(context, uid)
                anterior = uid
            }
        }
    }
    fun repository(uid: String) = DemandaContaRepository(uid, replica, { auth.usuario.value?.uid }) {
        AgendadorSincronizacao.agora(context, it)
    }
    suspend fun sincronizar(uid: String): Boolean = mutex.withLock {
        val nuvem = remoto ?: return@withLock false
        SincronizarDemandasUseCase(replica, nuvem) { auth.usuario.value?.uid }(uid)
    }
}
