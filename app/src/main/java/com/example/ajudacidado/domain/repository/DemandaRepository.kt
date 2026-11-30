package com.example.ajudacidado.domain.repository

import com.example.ajudacidado.domain.model.Demanda

interface DemandaRepository {

    suspend fun registrar(demanda: Demanda)

    suspend fun buscarPorId(id: String): Demanda?

    suspend fun listarTodas(): List<Demanda>

    /** Atualização condicional: não apaga nem reabre estados terminais. */
    suspend fun cancelar(id: String): Boolean

    /** Exclui somente CANCELADA/RECUSADA com retenção comprovadamente vencida. */
    suspend fun limparExpiradas(): Int
}
