package com.example.ajudacidado.domain.repository

import com.example.ajudacidado.domain.model.*

interface NuvemDemandas {
    suspend fun enviar(alteracao: AlteracaoPendente): ResultadoEnvio
    suspend fun listar(uid: String): List<VersaoRemota>
}
interface ReplicaLocal {
    suspend fun pendentes(uid: String): List<AlteracaoPendente>
    suspend fun confirmar(alteracao: AlteracaoPendente, remoto: VersaoRemota)
    suspend fun conflito(alteracao: AlteracaoPendente, remoto: VersaoRemota)
    suspend fun falha(alteracao: AlteracaoPendente)
    suspend fun receber(uid: String, remotos: List<VersaoRemota>)
}
