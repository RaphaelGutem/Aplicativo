package com.example.ajudacidado.data.local

import com.example.ajudacidado.data.local.entity.*
import com.example.ajudacidado.domain.model.Demanda
import kotlinx.coroutines.flow.Flow

/** Porta local para testar o escopo do Repository sem simular o framework Room. */
interface ArmazenamentoConta {
    fun observar(uid: String): Flow<List<Demanda>>
    fun observarPendencias(uid: String): Flow<List<PendenciaSyncEntity>>
    fun observarLegadas(): Flow<List<DemandaEntity>>
    suspend fun listar(uid: String): List<Demanda>
    suspend fun buscar(uid: String, id: String): Demanda?
    suspend fun salvar(uid: String, demanda: Demanda)
    suspend fun cancelar(uid: String, id: String): Boolean
    suspend fun excluir(uid: String, id: String): Boolean
    suspend fun migrarLegadas(uid: String, ids: List<String>): Int
    suspend fun limpar(uid: String): Int
    suspend fun resolver(uid: String, id: String, manterLocal: Boolean)
}
