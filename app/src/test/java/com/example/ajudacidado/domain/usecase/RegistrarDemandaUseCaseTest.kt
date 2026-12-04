
package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.DemandaRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RegistrarDemandaUseCaseTest {

    private class FakeDemandaRepository : DemandaRepository {
        override suspend fun limparExpiradas() = 0
        val demandas = mutableListOf<Demanda>()
        override suspend fun cancelar(id: String) = false

        override suspend fun registrar(demanda: Demanda) {
            demandas.add(demanda)
        }

        override suspend fun buscarPorId(id: String): Demanda? {
            return demandas.find { it.id == id }
        }

        override suspend fun listarTodas(): List<Demanda> {
            return demandas.toList()
        }
    }

    private fun criarDemanda(
        titulo: String = "Buraco na rua",
        descricao: String = "Buraco próximo à escola"
    ) = Demanda(
        id = "123",
        titulo = titulo,
        descricao = descricao,
        categoria = Categoria.INFRAESTRUTURA,
        prioridade = Prioridade.ALTA,
        status = StatusDemanda.RECEBIDA,
        localizacao = null,
        dataCriacao = 1763300000000L
    )

    @Test
    fun deveRegistrarDemandaValida() = runBlocking {
        val repository = FakeDemandaRepository()
        val useCase = RegistrarDemandaUseCase(
            repository,
            ValidarDemandaUseCase()
        )

        val resultado = useCase(criarDemanda())

        assertTrue(resultado)
        assertEquals(1, repository.demandas.size)
    }

    @Test
    fun naoDeveRegistrarDemandaSemTitulo() = runBlocking {
        val repository = FakeDemandaRepository()
        val useCase = RegistrarDemandaUseCase(
            repository,
            ValidarDemandaUseCase()
        )

        val resultado = useCase(criarDemanda(titulo = ""))

        assertFalse(resultado)
        assertEquals(0, repository.demandas.size)
    }

    @Test
    fun naoDeveRegistrarDemandaSemDescricao() = runBlocking {
        val repository = FakeDemandaRepository()
        val useCase = RegistrarDemandaUseCase(
            repository,
            ValidarDemandaUseCase()
        )

        val resultado = useCase(criarDemanda(descricao = ""))

        assertFalse(resultado)
        assertEquals(0, repository.demandas.size)
    }

    @Test
    fun propagaFalhaDePersistenciaParaCamadaQueTrataErro() = runBlocking {
        val repository = object : DemandaRepository {
            override suspend fun limparExpiradas() = 0
            override suspend fun cancelar(id: String) = false
            override suspend fun registrar(demanda: Demanda) = throw IllegalStateException("banco indisponível")
            override suspend fun buscarPorId(id: String): Demanda? = null
            override suspend fun listarTodas(): List<Demanda> = emptyList()
        }
        val useCase = RegistrarDemandaUseCase(repository, ValidarDemandaUseCase())

        try {
            useCase(criarDemanda())
            fail("A falha de persistência deve chegar à camada de apresentação")
        } catch (exception: IllegalStateException) {
            assertEquals("banco indisponível", exception.message)
        }
    }
}
