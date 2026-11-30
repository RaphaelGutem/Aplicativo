package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.Cidadao

class ValidarCidadaoUseCase {
    fun nomeValido(nome: String) = nome.isNotBlank()
    fun emailValido(email: String) = email.trim().matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
    operator fun invoke(cidadao: Cidadao) = nomeValido(cidadao.nome) && emailValido(cidadao.email)
}
