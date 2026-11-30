package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.repository.CidadaoRepository

enum class ResultadoCadastroCidadao { SUCESSO, DADOS_INVALIDOS, JA_EXISTE, FALHA }

class CadastrarCidadaoUseCase(private val repository: CidadaoRepository) {
    suspend operator fun invoke(cidadao: Cidadao): ResultadoCadastroCidadao {
        if (!ValidarCidadaoUseCase()(cidadao)) return ResultadoCadastroCidadao.DADOS_INVALIDOS
        val normalizado = cidadao.copy(nome = cidadao.nome.trim(), email = cidadao.email.trim())
        return if (repository.cadastrar(normalizado)) ResultadoCadastroCidadao.SUCESSO
        else ResultadoCadastroCidadao.JA_EXISTE
    }
}
