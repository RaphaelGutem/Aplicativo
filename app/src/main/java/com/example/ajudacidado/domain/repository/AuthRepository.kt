package com.example.ajudacidado.domain.repository

import com.example.ajudacidado.domain.model.UsuarioConta
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val configurado: Boolean
    val usuario: StateFlow<UsuarioConta?>
    suspend fun cadastrar(nome: String, email: String, senha: String)
    suspend fun entrar(email: String, senha: String)
    suspend fun redefinir(email: String)
    suspend fun atualizarNome(nome: String)
    fun sair()
}
