package com.example.ajudacidado.domain.model

/** Parede em UTC; decorrido inclui suspensão e não depende do horário ajustável. */
data class Instante(val paredeMillis: Long, val decorridoMillis: Long, val inicializacao: Int?)

fun interface Relogio {
    fun agora(): Instante
}

data class MarcacaoRetencao(
    val dataEstado: Long? = null,
    val acumuladoMillis: Long = 0,
    val ultimoDecorridoMillis: Long? = null,
    val inicializacao: Int? = null
)
