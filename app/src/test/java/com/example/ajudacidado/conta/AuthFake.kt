package com.example.ajudacidado.conta

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow

class AuthFake : AuthRepository {
    override val configurado = true
    override val usuario = MutableStateFlow<UsuarioConta?>(null)
    var erro: ErroConta? = null
    var chamadas = 0
    var emailRecebido = ""
    var senhaRecebida = ""
    var esperar: (suspend () -> Unit)? = null
    private suspend fun checar() { chamadas++; esperar?.invoke(); erro?.let { throw FalhaConta(it) } }
    override suspend fun cadastrar(nome: String, email: String, senha: String) {
        checar(); emailRecebido = email; senhaRecebida = senha; usuario.value = UsuarioConta("A", nome, email)
    }
    override suspend fun entrar(email: String, senha: String) {
        checar(); emailRecebido = email; senhaRecebida = senha; usuario.value = UsuarioConta("A", "Ana", email)
    }
    override suspend fun redefinir(email: String) { checar(); emailRecebido = email }
    override suspend fun atualizarNome(nome: String) { checar(); usuario.value = requireNotNull(usuario.value).copy(nome = nome) }
    override fun sair() { usuario.value = null }
}
