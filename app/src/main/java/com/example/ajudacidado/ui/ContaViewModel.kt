package com.example.ajudacidado.ui

import androidx.lifecycle.*
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.AuthRepository
import com.example.ajudacidado.domain.usecase.ContaUseCases
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoOperacaoConta(val ocupado: Boolean = false, val mensagem: String? = null, val erro: Boolean = false)
class ContaViewModel(private val auth: AuthRepository) : ViewModel() {
    val usuario = auth.usuario
    val configurado = auth.configurado
    private val estado = MutableStateFlow(EstadoOperacaoConta())
    val operacao = estado.asStateFlow()
    private val useCases = ContaUseCases(auth)
    private var geracao = 0
    fun limparMensagem() { if (!estado.value.ocupado) estado.value = EstadoOperacaoConta() }
    private fun executar(sucesso: String? = null, acao: suspend () -> Unit) {
        if (estado.value.ocupado) return
        val atual = geracao
        estado.value = EstadoOperacaoConta(ocupado = true)
        viewModelScope.launch {
            try { acao(); if (atual == geracao) estado.value = EstadoOperacaoConta(mensagem = sucesso) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { if (atual == geracao) estado.value = EstadoOperacaoConta(
                mensagem = ((e as? FalhaConta)?.codigo ?: ErroConta.SERVICO).mensagem(), erro = true) }
        }
    }
    fun entrar(email: String, senha: String) = executar { useCases.entrar(email, senha) }
    fun cadastrar(nome: String, email: String, senha: String, confirmacao: String) =
        executar { useCases.cadastrar(nome, email, senha, confirmacao) }
    fun redefinir(email: String) = executar("Se houver uma conta para este e-mail, você receberá as instruções de redefinição. Verifique também o spam.") { useCases.redefinir(email) }
    fun atualizarNome(nome: String) = executar("Nome atualizado.") { useCases.atualizarNome(nome) }
    fun sair() { geracao++; auth.sair(); estado.value = EstadoOperacaoConta() }
}
class ContaViewModelFactory(private val auth: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ContaViewModel::class.java))
        @Suppress("UNCHECKED_CAST")
        return ContaViewModel(auth) as T
    }
}
