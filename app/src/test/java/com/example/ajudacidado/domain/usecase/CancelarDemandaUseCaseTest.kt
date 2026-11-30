package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.DemandaRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CancelarDemandaUseCaseTest {
    private class FakeRepository(var demanda: Demanda? = null) : DemandaRepository {
        override suspend fun limparExpiradas() = 0
        var chamadas = 0
        var permitirAtualizacao = true
        override suspend fun registrar(demanda: Demanda) { this.demanda = demanda }
        override suspend fun buscarPorId(id: String) = demanda?.takeIf { it.id == id }
        override suspend fun listarTodas() = listOfNotNull(demanda)
        override suspend fun cancelar(id: String): Boolean {
            chamadas++
            if (!permitirAtualizacao) return false
            demanda = demanda?.copy(status = StatusDemanda.CANCELADA)
            return true
        }
    }
    private fun demanda(status: StatusDemanda) = Demanda("id", "Título", "Descrição", Categoria.OUTROS, Prioridade.MEDIA, status, null, 1L)

    @Test
    fun somenteRecebidaEmAnaliseEEmAndamentoPodemSerCanceladas() = runTest {
        val ativos = setOf(StatusDemanda.RECEBIDA, StatusDemanda.EM_ANALISE, StatusDemanda.EM_ANDAMENTO)
        StatusDemanda.entries.forEach { status ->
            val original = demanda(status)
            val repository = FakeRepository(original)
            val resultado = CancelarDemandaUseCase(repository)("id")
            assertEquals(status.name, status in ativos, resultado)
            assertEquals(if (status in ativos) original.copy(status = StatusDemanda.CANCELADA) else original, repository.demanda)
            assertEquals(if (status in ativos) 1 else 0, repository.chamadas)
        }
    }

    @Test
    fun idAusenteOuEmBrancoNaoAlteraRepositorio() = runTest {
        val repository = FakeRepository()
        val cancelar = CancelarDemandaUseCase(repository)
        assertFalse(cancelar("   "))
        assertFalse(cancelar("inexistente"))
        assertEquals(0, repository.chamadas)
    }

    @Test
    fun atualizacaoConcorrenteRejeitadaNaoRetornaSucesso() = runTest {
        val original = demanda(StatusDemanda.RECEBIDA)
        val repository = FakeRepository(original).apply { permitirAtualizacao = false }
        assertFalse(CancelarDemandaUseCase(repository)("id"))
        assertEquals(original, repository.demanda)
    }
}
