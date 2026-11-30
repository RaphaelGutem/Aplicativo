package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.AuthRepository
import java.util.Locale

class ContaUseCases(private val auth: AuthRepository) {
    private fun email(valor: String): String {
        val normalizado = valor.trim().lowercase(Locale.ROOT)
        if (!ValidarCidadaoUseCase().emailValido(normalizado)) throw FalhaConta(ErroConta.EMAIL)
        return normalizado
    }
    suspend fun cadastrar(nome: String, endereco: String, senha: String, confirmacao: String) {
        if (nome.isBlank() || endereco.isBlank() || senha.isBlank()) throw FalhaConta(ErroConta.CAMPOS)
        val normalizado = email(endereco)
        if (senha.length < 6 || senha.length > 4096) throw FalhaConta(ErroConta.SENHA)
        if (senha != confirmacao) throw FalhaConta(ErroConta.CONFIRMACAO)
        auth.cadastrar(nome.trim(), normalizado, senha)
    }
    suspend fun entrar(endereco: String, senha: String) {
        if (endereco.isBlank() || senha.isBlank()) throw FalhaConta(ErroConta.CAMPOS)
        auth.entrar(email(endereco), senha)
    }
    suspend fun redefinir(endereco: String) = auth.redefinir(email(endereco))
    suspend fun atualizarNome(nome: String) {
        if (nome.isBlank()) throw FalhaConta(ErroConta.CAMPOS)
        auth.atualizarNome(nome.trim())
    }
}
