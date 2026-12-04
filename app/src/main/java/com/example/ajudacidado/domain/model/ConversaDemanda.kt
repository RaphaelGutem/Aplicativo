package com.example.ajudacidado.domain.model

enum class PapelMensagem { USUARIO, ASSISTENTE }
data class MensagemConversa(val papel: PapelMensagem, val texto: String)
data class RascunhoDemanda(
    val titulo: String = "",
    val descricao: String = "",
    val categoria: Categoria? = null,
    val localizacao: String = ""
) {
    fun revisavel() = titulo.isNotBlank() && descricao.isNotBlank() && categoria != null
}
data class RespostaAssistente(val mensagem: String, val rascunho: RascunhoDemanda? = null)

/** Serviço externo de coleta; nunca tem acesso ao Repository ou ao Room. */
fun interface AssistenteDemanda {
    suspend fun responder(historico: List<MensagemConversa>): RespostaAssistente
}
