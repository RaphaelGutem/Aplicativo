package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.Cidadao
import org.junit.Assert.*
import org.junit.Test

class ValidarCidadaoUseCaseTest {
    private val validar = ValidarCidadaoUseCase()
    @Test fun nomeZeroBrancosEUmCaractere() {
        assertFalse(validar.nomeValido(""))
        assertFalse(validar.nomeValido(" \t\n"))
        assertTrue(validar.nomeValido("Á"))
    }
    @Test fun emailClassesValidasEInvalidasSemVerificarIdentidade() {
        listOf("ana@example.org", "  ana+teste@exemplo.com.br  ").forEach { assertTrue(validar.emailValido(it)) }
        listOf("", " ", "ana", "ana@", "@example.org", "ana@example", "ana @example.org", "ana@@example.org").forEach { assertFalse(it, validar.emailValido(it)) }
        assertTrue(validar(Cidadao("Ana", "ana@example.org")))
    }
}
