package com.example.ajudacidado.conta

import com.example.ajudacidado.data.local.ArmazenamentoConta
import com.example.ajudacidado.data.local.entity.*
import com.example.ajudacidado.data.repository.DemandaContaRepository
import com.example.ajudacidado.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*

class DemandaContaRepositoryTest {
    @Test fun falhaNoAgendamentoAposCommitNaoInformaFalhaDeRegistroNemRepeteGravacao() = runBlocking {
        val local = Local(); var tentativas = 0
        val repo = DemandaContaRepository("A",local,{"A"}) { tentativas++; error("Agendador indisponível") }
        repo.registrar(demanda)
        assertEquals(1,local.dados.value.size); assertEquals(demanda,local.dados.value.single())
        assertEquals(1,tentativas)
    }
    private val demanda = Demanda("id","Título","Descrição",Categoria.OUTROS,Prioridade.MEDIA,StatusDemanda.RECEBIDA,null,1)
    private class Local : ArmazenamentoConta {
        val dados = MutableStateFlow<List<Demanda>>(emptyList()); val uids = mutableListOf<String>()
        var resultado = true; var removidas = 0; var importadas = 0; var falhar = false
        override fun observar(uid: String) = dados
        override fun observarPendencias(uid: String) = flowOf(emptyList<PendenciaSyncEntity>())
        override fun observarLegadas() = flowOf(emptyList<DemandaEntity>())
        override suspend fun listar(uid: String) = dados.value.also { uids += uid }
        override suspend fun buscar(uid: String, id: String) = dados.value.firstOrNull { it.id == id }.also { uids += uid }
        override suspend fun salvar(uid: String, demanda: Demanda) { if (falhar) error("Room indisponível"); uids += uid; dados.value = listOf(demanda) }
        override suspend fun cancelar(uid: String, id: String) = resultado.also { uids += uid }
        override suspend fun excluir(uid: String, id: String) = resultado.also { uids += uid }
        override suspend fun migrarLegadas(uid: String, ids: List<String>) = importadas.also { uids += uid }
        override suspend fun limpar(uid: String) = removidas.also { uids += uid }
        override suspend fun resolver(uid: String, id: String, manterLocal: Boolean) { uids += uid }
    }
    @Test fun registroConsultaEFluxoUsamUidCapturado() = runBlocking {
        val local = Local(); val agendados = mutableListOf<String>()
        val repo = DemandaContaRepository("A",local,{"A"}) { agendados += it }
        repo.registrar(demanda); assertEquals(demanda,repo.buscarPorId("id"))
        assertEquals(listOf(demanda),repo.listarTodas()); assertEquals(listOf(demanda),repo.demandas.first())
        assertTrue(local.uids.all { it == "A" }); assertEquals(listOf("A"),agendados)
    }
    @Test fun aposTrocaNenhumaOperacaoUsaUidDaNovaConta() = runBlocking {
        val local = Local(); var uid: String? = "A"; val repo = DemandaContaRepository("A",local,{uid}) { fail() }
        uid = "B"
        val acoes: List<suspend () -> Any?> = listOf({repo.registrar(demanda)},{repo.buscarPorId("id")},
            {repo.listarTodas()},{repo.cancelar("id")},{repo.excluir("id")},{repo.migrar(listOf("id"))},
            {repo.resolver("id",true)},{repo.limparExpiradas()},{repo.sincronizar()})
        for (acao in acoes) try { acao(); fail() } catch (_: IllegalStateException) { }
        local.dados.value = listOf(demanda)
        assertTrue(repo.demandas.first().isEmpty()); assertTrue(local.uids.isEmpty())
        uid = null; assertTrue(repo.demandas.first().isEmpty())
    }
    @Test fun cancelarExcluirSoAgendamQuandoHouveMudanca() = runBlocking {
        val local = Local(); var agendamentos = 0; val repo = DemandaContaRepository("A",local,{"A"}) { agendamentos++ }
        assertTrue(repo.cancelar("id")); assertTrue(repo.excluir("id")); assertEquals(2,agendamentos)
        local.resultado = false; assertFalse(repo.cancelar("id")); assertFalse(repo.excluir("id")); assertEquals(2,agendamentos)
    }
    @Test fun limpezaEMigracaoVaziasNaoGeramEnvioENaoAtribuemOutrasContas() = runBlocking {
        val local = Local(); var agendamentos = 0; val repo = DemandaContaRepository("A",local,{"A"}) { agendamentos++ }
        assertEquals(0,repo.migrar(emptyList())); assertEquals(0,repo.limparExpiradas()); assertEquals(0,agendamentos)
        local.importadas = 2; local.removidas = 1
        assertEquals(2,repo.migrar(listOf("um","dois"))); assertEquals(1,repo.limparExpiradas()); assertEquals(2,agendamentos)
        assertTrue(local.uids.all { it == "A" })
    }
    @Test fun resolverConflitoEAtualizacaoManualAgendamComUidOriginal() = runBlocking {
        val local = Local(); val agendados = mutableListOf<String>(); val repo = DemandaContaRepository("A",local,{"A"}) { agendados += it }
        repo.resolver("id",true); repo.resolver("id",false); repo.sincronizar()
        assertEquals(listOf("A","A","A"),agendados)
    }
    @Test fun falhaLocalNaoAnunciaSincronizacaoNemSalvamento() = runBlocking {
        val local = Local().also { it.falhar = true }; val repo = DemandaContaRepository("A",local,{"A"}) { fail() }
        try { repo.registrar(demanda); fail() } catch (_: IllegalStateException) { }
        assertTrue(local.dados.value.isEmpty())
    }
}
