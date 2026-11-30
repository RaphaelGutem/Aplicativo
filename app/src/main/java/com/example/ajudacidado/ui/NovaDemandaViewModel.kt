package com.example.ajudacidado.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.usecase.ConversarDemandaUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoConversa(
    val entrada: String = "",
    val mensagens: List<MensagemConversa> = emptyList(),
    val enviando: Boolean = false,
    val erro: String? = null,
    val rascunho: RascunhoDemanda? = null
)

class NovaDemandaViewModel(assistente: AssistenteDemanda?) : ViewModel() {
    val disponivel = assistente != null
    private val conversar = assistente?.let { ConversarDemandaUseCase(it) }
    private val estadoMutavel = MutableStateFlow(EstadoConversa())
    private var consulta: Job? = null
    val estado = estadoMutavel.asStateFlow()

    fun atualizarEntrada(texto: String) {
        if (!estado.value.enviando) estadoMutavel.value = estado.value.copy(entrada = texto, erro = null)
    }

    fun enviar() {
        val atual = estado.value
        val casoDeUso = conversar ?: return
        if (atual.enviando || atual.entrada.isBlank()) return
        if (atual.entrada.length > ConversarDemandaUseCase.MAX_TEXTO || atual.mensagens.size >= ConversarDemandaUseCase.MAX_MENSAGENS) {
            estadoMutavel.value = atual.copy(erro = "Limite da conversa atingido. Revise ou preencha o formulário manualmente.")
            return
        }
        estadoMutavel.value = atual.copy(enviando = true, erro = null)
        consulta = viewModelScope.launch {
            try {
                val mensagens = atual.mensagens + MensagemConversa(PapelMensagem.USUARIO, atual.entrada.trim())
                val resposta = casoDeUso(mensagens)
                currentCoroutineContext().ensureActive()
                estadoMutavel.value = EstadoConversa(
                    mensagens = mensagens + MensagemConversa(PapelMensagem.ASSISTENTE, resposta.mensagem),
                    rascunho = resposta.rascunho
                )
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) {
                estadoMutavel.value = atual.copy(erro = "Não foi possível consultar o assistente. Seu texto foi preservado; tente novamente ou use o formulário.")
            }
        }
    }

    fun limpar() { consulta?.cancel(); estadoMutavel.value = EstadoConversa() }
}

class NovaDemandaViewModelFactory(private val assistente: AssistenteDemanda?) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(NovaDemandaViewModel::class.java))
        @Suppress("UNCHECKED_CAST")
        return NovaDemandaViewModel(assistente) as T
    }
}
