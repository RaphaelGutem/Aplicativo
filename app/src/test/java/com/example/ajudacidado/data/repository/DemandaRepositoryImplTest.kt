package com.example.ajudacidado.data.repository

import com.example.ajudacidado.data.local.dao.DemandaDao
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.Prioridade
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.domain.model.Instante
import com.example.ajudacidado.domain.model.Relogio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DemandaRepositoryImplTest {
    private val relogio = Relogio { Instante(1_000L, 100L, 1) }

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

        override suspend fun listarParaLimpeza() = demandas.values.filter { it.status in listOf("CANCELADA", "RECUSADA") }
        override suspend fun atualizar(demanda: DemandaEntity) { demandas[demanda.id] = demanda }

        override suspend fun cancelar(id: String, cancelada: String, permitidos: List<String>, data: Long, elapsed: Long, boot: Int?): Int {
            val atual = demandas[id] ?: return 0
            if (atual.status !in permitidos) return 0
            demandas[id] = atual.copy(status = cancelada, dataAlteracaoStatus = data, retencaoAcumuladaMillis = 0, retencaoVerificacaoElapsed = elapsed, retencaoVerificacaoBoot = boot)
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
        dataCriacao = dataCriacao,
        dataAlteracaoStatus = 1_000L
    )

    @Test
    fun registraEBuscaDemandaPreservandoTodosOsCampos() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao(), relogio)
        val original = demanda()

        repository.registrar(original)

        assertEquals(original, repository.buscarPorId(original.id))
    }

    @Test
    fun retornaNuloQuandoDemandaNaoExiste() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao(), relogio)

        assertNull(repository.buscarPorId("inexistente"))
    }

    @Test
    fun listaDemandasDaMaisRecenteParaAMaisAntiga() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao(), relogio)
        val antiga = demanda(id = "antiga", dataCriacao = 1L)
        val recente = demanda(id = "recente", dataCriacao = 2L)

        repository.registrar(antiga)
        repository.registrar(recente)

        assertEquals(listOf(recente, antiga), repository.listarTodas())
    }

    @Test
    fun preservaValoresDeEnumELocalizacaoNulaNaConversao() = runBlocking {
        val repository = DemandaRepositoryImpl(FakeDemandaDao(), relogio)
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
        val repository = DemandaRepositoryImpl(FakeDemandaDao(), relogio)
        val original = demanda()
        repository.registrar(original)
        assertEquals(true, repository.cancelar(original.id))
        val cancelada = original.copy(status = StatusDemanda.CANCELADA)
        assertEquals(cancelada, repository.buscarPorId(original.id))
        assertEquals(listOf(cancelada), repository.listarTodas())
        assertEquals(false, repository.cancelar(original.id))
        assertEquals(false, repository.cancelar("inexistente"))
    }

    @Test
    fun limpezaExcluiElegivelNoLimiteENaoApagaAtivaOuRenovaMesmoEstado() = runBlocking {
        var agora = Instante(1_800_000_000_000, 1_000, 1)
        val dao = FakeDemandaDao()
        val repository = DemandaRepositoryImpl(dao, Relogio { agora })
        val original = demanda().copy(status = StatusDemanda.RECUSADA)
        repository.registrar(original)
        repository.registrar(demanda(id = "ativa"))
        val inicio = dao.buscarPorId(original.id)!!.dataAlteracaoStatus
        agora = agora.copy(paredeMillis = agora.paredeMillis + 86_399_999, decorridoMillis = agora.decorridoMillis + 86_399_999)
        repository.registrar(original.copy(titulo = "Título revisado"))
        assertEquals(inicio, dao.buscarPorId(original.id)!!.dataAlteracaoStatus)
        assertEquals(0, repository.limparExpiradas())
        agora = agora.copy(paredeMillis = agora.paredeMillis + 1, decorridoMillis = agora.decorridoMillis + 1)
        assertEquals(1, repository.limparExpiradas())
        assertEquals(0, repository.limparExpiradas())
        assertEquals(listOf("ativa"), repository.listarTodas().map { it.id })
    }

    @Test
    fun transicaoReiniciaMarcacaoEDecisaoAnteriorNaoApagaRegistroAtualizado() = runBlocking {
        var agora = Instante(1_800_000_000_000, 1_000, 1)
        val dao = FakeDemandaDao()
        val repository = DemandaRepositoryImpl(dao, Relogio { agora })
        val original = demanda()
        repository.registrar(original)
        val ativa = dao.buscarPorId(original.id)!!
        assertEquals(0, dao.aplicarRetencao(ativa, ativa, true))
        agora = agora.copy(paredeMillis = agora.paredeMillis + 10, decorridoMillis = agora.decorridoMillis + 10)
        repository.registrar(original.copy(status = StatusDemanda.RECUSADA))
        val snapshot = dao.buscarPorId(original.id)!!
        assertEquals(agora.paredeMillis, snapshot.dataAlteracaoStatus)
        repository.registrar(original.copy(status = StatusDemanda.RECUSADA, descricao = "Dados atualizados"))
        assertEquals(0, dao.aplicarRetencao(snapshot, snapshot, true))
        assertEquals("Dados atualizados", repository.buscarPorId(original.id)!!.descricao)
    }
}
