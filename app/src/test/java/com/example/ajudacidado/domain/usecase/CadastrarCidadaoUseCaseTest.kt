package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.repository.CidadaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CadastrarCidadaoUseCaseTest {
    private class FakeRepository : CidadaoRepository {
        val perfil = MutableStateFlow<Cidadao?>(null)
        var chamadas = 0
        override fun observarAtual() = perfil
        override suspend fun cadastrar(cidadao: Cidadao): Boolean {
            chamadas++
            if (perfil.value != null) return false
            perfil.value = cidadao
            return true
        }
    }

    @Test
    fun rejeitaNomeVazioEEmailsInvalidosSemPersistir() = runTest {
        val repository = FakeRepository()
        val cadastrar = CadastrarCidadaoUseCase(repository)
        val invalidos = listOf(
            Cidadao(" ", "ana@example.org"), Cidadao("Ana", ""),
            Cidadao("Ana", "ana"), Cidadao("Ana", "ana@"), Cidadao("Ana", "ana @example.org")
        )
        invalidos.forEach { assertEquals(ResultadoCadastroCidadao.DADOS_INVALIDOS, cadastrar(it)) }
        assertEquals(0, repository.chamadas)
        assertNull(repository.perfil.value)
    }

    @Test
    fun normalizaEspacosEPreservaNomeComAcentos() = runTest {
        val repository = FakeRepository()
        assertEquals(ResultadoCadastroCidadao.SUCESSO, CadastrarCidadaoUseCase(repository)(Cidadao("  João Silva  ", " joao@example.org ")))
        assertEquals(Cidadao("João Silva", "joao@example.org"), repository.perfil.value)
    }

    @Test
    fun segundoCadastroNaoSobrescrevePerfilAnterior() = runTest {
        val repository = FakeRepository()
        val cadastrar = CadastrarCidadaoUseCase(repository)
        val original = Cidadao("Ana", "ana@example.org")
        cadastrar(original)
        assertEquals(ResultadoCadastroCidadao.JA_EXISTE, cadastrar(Cidadao("José", "jose@example.org")))
        assertEquals(original, repository.perfil.value)
    }
}
