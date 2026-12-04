package com.example.ajudacidado.domain.model

enum class StatusDemanda {
    RECEBIDA,
    EM_ANALISE,
    EM_ANDAMENTO,
    CONCLUIDA,
    RECUSADA,
    CANCELADA;

    fun podeCancelar() = this in setOf(RECEBIDA, EM_ANALISE, EM_ANDAMENTO)
}
