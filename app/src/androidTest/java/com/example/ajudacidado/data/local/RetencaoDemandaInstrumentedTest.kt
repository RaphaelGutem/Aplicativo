package com.example.ajudacidado.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.*
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.data.repository.CidadaoRepositoryImpl
import com.example.ajudacidado.data.repository.DemandaRepositoryImpl
import com.example.ajudacidado.data.worker.LimpezaDemandasWorker
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.usecase.AvaliarRetencaoDemandaUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class RetencaoDemandaInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nomeBanco = "retencao-test-${UUID.randomUUID()}.db"
    private var banco: AppDatabase? = null
    private val prazo = AvaliarRetencaoDemandaUseCase.PRAZO_MILLIS
    private val inicio = Instante(1_800_000_000_000, 1_000, 10)
    private var instante = inicio
    private val relogio = Relogio { instante }
    private fun apos(millis: Long) { instante = inicio.copy(paredeMillis = inicio.paredeMillis + millis, decorridoMillis = inicio.decorridoMillis + millis) }
    private fun abrir(): AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, nomeBanco)
        .addMigrations(DatabaseProvider.MIGRATION_3_4, DatabaseProvider.MIGRATION_4_5).build().also { banco = it }
    private fun demanda(id: String, status: StatusDemanda) = Demanda(id, "Título $id", "Descrição", Categoria.OUTROS, Prioridade.MEDIA, status, null, 1)

    @After fun fechar() {
        banco?.close()
        context.deleteDatabase(nomeBanco)
    }

    @Test fun canceladaERecusadaPermanecemAte24HorasESaoExcluidasDefinitivamenteAposReabrir() = runBlocking {
        var db = abrir()
        var repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        StatusDemanda.entries.forEach { repository.registrar(demanda(it.name, it)) }
        apos(prazo - 1)
        assertEquals(0, repository.limparExpiradas())
        assertEquals(6, db.demandaDao().listarTodas().size)
        db.close()

        db = abrir()
        repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        apos(prazo)
        assertEquals(2, repository.limparExpiradas())
        assertNull(db.demandaDao().buscarPorId("CANCELADA"))
        assertNull(db.demandaDao().buscarPorId("RECUSADA"))
        assertEquals(4, db.demandaDao().listarTodas().size)
        assertEquals(0, repository.limparExpiradas())
        apos(prazo * 10)
        assertEquals(0, repository.limparExpiradas())
        db.close()
        assertEquals(4, abrir().demandaDao().listarTodas().size)
    }

    @Test fun cancelarAgoraNaoUsaDataCriacaoENovaMudancaReiniciaPrazoSemRenovarMesmoEstado() = runBlocking {
        val db = abrir()
        val repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        val original = demanda("transicao", StatusDemanda.RECEBIDA)
        repository.registrar(original)
        apos(prazo * 10)
        assertTrue(repository.cancelar(original.id))
        val cancelada = db.demandaDao().buscarPorId(original.id)!!
        assertEquals(instante.paredeMillis, cancelada.dataAlteracaoStatus)
        assertEquals(0, repository.limparExpiradas())
        assertFalse(repository.cancelar(original.id))
        apos(prazo * 10 + prazo / 2)
        repository.registrar(original.copy(status = StatusDemanda.RECUSADA))
        val recusadaEm = instante.paredeMillis
        apos(prazo * 11)
        repository.registrar(original.copy(status = StatusDemanda.RECUSADA, titulo = "Conteúdo atualizado"))
        assertEquals(recusadaEm, db.demandaDao().buscarPorId(original.id)!!.dataAlteracaoStatus)
        assertEquals(0, repository.limparExpiradas())
        apos(prazo * 11 + prazo / 2)
        assertEquals(1, repository.limparExpiradas())
    }

    @Test fun retornarAEstadoAtivoImpedeLimpezaELeiturasLimpamExpirados() = runBlocking {
        val db = abrir()
        val repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        val original = demanda("estado", StatusDemanda.RECUSADA)
        repository.registrar(original)
        apos(prazo / 2)
        repository.registrar(original.copy(status = StatusDemanda.EM_ANALISE))
        apos(prazo * 2)
        assertEquals(StatusDemanda.EM_ANALISE, repository.buscarPorId(original.id)!!.status)
        repository.registrar(original.copy(id = "expira"))
        apos(prazo * 3)
        assertEquals(listOf("estado"), repository.listarTodas().map { it.id })
        assertNull(db.demandaDao().buscarPorId("expira"))
    }

    @Test fun decisaoAntigaNaoExcluiEstadoAlteradoConcorrentemente() = runBlocking {
        val db = abrir()
        val repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        val original = demanda("concorrente", StatusDemanda.RECUSADA)
        repository.registrar(original)
        val snapshot = db.demandaDao().buscarPorId(original.id)!!
        apos(prazo)
        repository.registrar(original.copy(status = StatusDemanda.EM_ANDAMENTO))
        assertEquals(0, db.demandaDao().aplicarRetencao(snapshot, snapshot, true))
        assertEquals(StatusDemanda.EM_ANDAMENTO, repository.buscarPorId(original.id)!!.status)
    }

    @Test fun migracao3Para4PreservaPerfilEDemandasLegadasSemInventarDataAntiga() = runBlocking {
        context.openOrCreateDatabase(nomeBanco, Context.MODE_PRIVATE, null).use { antiga ->
            antiga.execSQL("CREATE TABLE demandas (id TEXT NOT NULL PRIMARY KEY, titulo TEXT NOT NULL, descricao TEXT NOT NULL, categoria TEXT NOT NULL, prioridade TEXT NOT NULL, status TEXT NOT NULL, localizacao TEXT, dataCriacao INTEGER NOT NULL)")
            antiga.execSQL("CREATE TABLE cidadaos (id INTEGER NOT NULL, nome TEXT NOT NULL, email TEXT NOT NULL, PRIMARY KEY(id))")
            antiga.execSQL("INSERT INTO cidadaos VALUES (1, 'Perfil legado', 'legado@example.org')")
            antiga.execSQL("INSERT INTO demandas VALUES ('legada', 'Título', 'Descrição', 'OUTROS', 'MEDIA', 'CANCELADA', NULL, 1)")
            antiga.version = 3
        }
        val db = abrir()
        assertEquals(Cidadao("Perfil legado", "legado@example.org"), CidadaoRepositoryImpl(db.cidadaoDao()).observarAtual().first())
        assertNull(db.demandaDao().buscarPorId("legada")!!.dataAlteracaoStatus)
        val repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        assertEquals(0, repository.limparExpiradas())
        assertEquals(inicio.paredeMillis, db.demandaDao().buscarPorId("legada")!!.dataAlteracaoStatus)
        db.close()
        val novoRepository = DemandaRepositoryImpl(abrir().demandaDao(), relogio)
        apos(prazo - 1)
        assertEquals(0, novoRepository.limparExpiradas())
        apos(prazo)
        assertEquals(1, novoRepository.limparExpiradas())
    }

    private fun worker(repository: DemandaRepository): LimpezaDemandasWorker =
        TestListenableWorkerBuilder<LimpezaDemandasWorker>(context).setWorkerFactory(object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker =
                LimpezaDemandasWorker(appContext, workerParameters, repository)
        }).build()

    @Test fun workerExecutaLimpezaPersistenteERepeticaoNaoAlteraOutrosEstados() = runBlocking {
        val db = abrir()
        val repository = DemandaRepositoryImpl(db.demandaDao(), relogio)
        repository.registrar(demanda("cancelada", StatusDemanda.CANCELADA))
        repository.registrar(demanda("recusada", StatusDemanda.RECUSADA))
        repository.registrar(demanda("ativa", StatusDemanda.RECEBIDA))
        apos(prazo)
        assertEquals(ListenableWorker.Result.success(workDataOf("excluidas" to 2)), worker(repository).doWork())
        assertEquals(ListenableWorker.Result.success(workDataOf("excluidas" to 0)), worker(repository).doWork())
        assertEquals(listOf("ativa"), db.demandaDao().listarTodas().map { it.id })
    }

    @Test fun workerReagendaFalhaEPreservaCancelamentoDeCoroutine() = runBlocking {
        var cancelarCoroutine = false
        val repository = object : DemandaRepository {
            override suspend fun registrar(demanda: Demanda) = Unit
            override suspend fun buscarPorId(id: String): Demanda? = null
            override suspend fun listarTodas(): List<Demanda> = emptyList()
            override suspend fun cancelar(id: String) = false
            override suspend fun limparExpiradas(): Int {
                if (cancelarCoroutine) throw CancellationException("interrompida")
                throw IllegalStateException("banco indisponível")
            }
        }
        assertEquals(ListenableWorker.Result.retry(), worker(repository).doWork())
        cancelarCoroutine = true
        try {
            worker(repository).doWork()
            fail("Deveria propagar cancelamento de coroutine")
        } catch (_: CancellationException) { /* Não transforma cancelamento em sucesso/retry. */ }
    }
}
