package com.example.ajudacidado.domain.model

data class VersaoRemota(val uid: String, val id: String, val versao: Long, val mutacao: String,
    val atualizadoEm: Long, val demanda: Demanda?)
data class AlteracaoPendente(val uid: String, val id: String, val mutacao: String, val versaoBase: Long,
    val demanda: Demanda?)
data class ResultadoEnvio(val remoto: VersaoRemota, val conflito: Boolean)
