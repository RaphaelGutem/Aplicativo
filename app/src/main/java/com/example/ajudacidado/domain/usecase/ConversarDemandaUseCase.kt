package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.*

class ConversarDemandaUseCase(private val assistente: AssistenteDemanda) {
    suspend operator fun invoke(historico: List<MensagemConversa>): RespostaAssistente {
        require(historico.isNotEmpty() && historico.size <= MAX_MENSAGENS)
        require(historico.last().papel == PapelMensagem.USUARIO)
        require(historico.all { it.texto.isNotBlank() && it.texto.length <= MAX_TEXTO })
        val resposta = assistente.responder(historico.toList())
        require(resposta.mensagem.isNotBlank() && resposta.mensagem.length <= MAX_TEXTO)
        return resposta
    }
    companion object {
        const val MAX_MENSAGENS = 20
        const val MAX_TEXTO = 4_000
    }
}
