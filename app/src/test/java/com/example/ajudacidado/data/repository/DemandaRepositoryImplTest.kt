package com.example.ajudacidado.data.repository

import com.example.ajudacidado.data.local.dao.DemandaDao
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.Prioridade
import com.example.ajudacidado.domain.model.StatusDemanda
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DemandaRepositoryImplTest {

    private class FakeDemandaDao : DemandaDao {
        private val demandas = mutableMapOf<String, DemandaEntity>()

        override suspend fun inserir(demanda: DemandaEntity) {
            demandas[demanda.id] = demanda
        }

        override suspend fun buscarPorId(id: String): DemandaEntity? = demandas[id]

        override suspend fun listarTodas(): List<DemandaEntity> =
            demandas.values.sortedByDescending { it.dataCriacao }

        override suspend fun excluirPorId(id: String) {
            demandas.remove(id)
        }

        override suspend fun cancelar(id: String, cancelada: String, permitidos: List<String>): Int {
            val atual = demandas[id] ?: return 0
            if (atual.status !in permitidos) return 0
            demandas[id] = atual.copy(status = cancelada)
            return 1
        }
    }

    private fun demanda(id: String = "id-1", dataCriacao: Long = 100L) = Demanda(
        id = id,
        titulo = "Buraco na rua",
        descricao = "Há um buraco próximo à escola",
        categoria = Categoria.INFRAESTRUTURA,
        prioridade = Prioridade.ALTA,
        status = StatusDemanda.RECEBIDA,
        localizacao = "Rua A",
        dataCriacao = dataCriacao
    )

    @Test
    fun registraEBuscaDemandaPreservandoTodosOsCampos() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao())
        val original = demanda()

        repository.registrar(original)

        assertEquals(original, repository.buscarPorId(original.id))
    }

    @Test
    fun retornaNuloQuandoDemandaNaoExiste() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao())

        assertNull(repository.buscarPorId("inexistente"))
    }

    @Test
    fun listaDemandasDaMaisRecenteParaAMaisAntiga() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao())
        val antiga = demanda(id = "antiga", dataCriacao = 1L)
        val recente = demanda(id = "recente", dataCriacao = 2L)

        repository.registrar(antiga)
        repository.registrar(recente)

        assertEquals(listOf(recente, antiga), repository.listarTodas())
    }

    @Test
    fun preservaValoresDeEnumELocalizacaoNulaNaConversao() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao())
        val original = demanda(id = "critica", dataCriacao = 7L).copy(
            categoria = Categoria.MEIO_AMBIENTE,
            prioridade = Prioridade.CRITICA,
            status = StatusDemanda.CONCLUIDA,
            localizacao = null
        )

        repository.registrar(original)

        assertEquals(original, repository.buscarPorId("critica"))
    }

    @Test
    fun cancelaSemApagarOuAlterarOsOutrosCampos() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao())
        val original = demanda()
        repository.registrar(original)
        assertEquals(true, repository.cancelar(original.id))
        val cancelada = original.copy(status = StatusDemanda.CANCELADA)
        assertEquals(cancelada, repository.buscarPorId(original.id))
        assertEquals(listOf(cancelada), repository.listarTodas())
        assertEquals(false, repository.cancelar(original.id))
        assertEquals(false, repository.cancelar("inexistente"))
    }
}
