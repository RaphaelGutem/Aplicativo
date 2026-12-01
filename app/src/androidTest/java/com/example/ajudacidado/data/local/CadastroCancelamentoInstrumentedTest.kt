package com.example.ajudacidado.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.data.repository.CidadaoRepositoryImpl
import com.example.ajudacidado.data.repository.DemandaRepositoryImpl
import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.domain.model.Instante
import com.example.ajudacidado.domain.model.Relogio
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class CadastroCancelamentoInstrumentedTest {
    private val relogio = Relogio { Instante(1_000L, 100L, 1) }
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nomeBanco = "cadastro-cancelamento-test-${UUID.randomUUID()}.db"
    private var database: AppDatabase? = null

    private fun abrir(): AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, nomeBanco)
        .addMigrations(DatabaseProvider.MIGRATION_2_3, DatabaseProvider.MIGRATION_3_4, DatabaseProvider.MIGRATION_4_5).build().also { database = it }

    @After fun limparSomenteBancoDeTeste() {
        database?.close()
        context.deleteDatabase(nomeBanco)
    }

    private fun demanda(id: String, status: String = "RECEBIDA") = DemandaEntity(
        id, "Título preservado", "Descrição", "OUTROS", "MEDIA", status, "Rua de teste", 1L
    )

    @Test
    fun migraVersao2PreservaDemandaECadastroECancelamentoSobrevivemAReabertura() = runBlocking {
        context.openOrCreateDatabase(nomeBanco, Context.MODE_PRIVATE, null).use { antiga ->
            antiga.execSQL("CREATE TABLE demandas (id TEXT NOT NULL PRIMARY KEY, titulo TEXT NOT NULL, descricao TEXT NOT NULL, categoria TEXT NOT NULL, prioridade TEXT NOT NULL, status TEXT NOT NULL, localizacao TEXT, dataCriacao INTEGER NOT NULL)")
            antiga.execSQL("INSERT INTO demandas VALUES (?, ?, ?, ?, ?, ?, ?, ?)", arrayOf<Any>("legado", "Título preservado", "Descrição", "OUTROS", "MEDIA", "RECEBIDA", "Rua de teste", 1L))
            antiga.version = 2
        }
        val banco = abrir()
        assertEquals(demanda("legado"), banco.demandaDao().buscarPorId("legado"))
        val cidadao = Cidadao("Ana de teste", "ana@example.org")
        val cidadaos = CidadaoRepositoryImpl(banco.cidadaoDao())
        assertTrue(cidadaos.cadastrar(cidadao))
        assertFalse(cidadaos.cadastrar(Cidadao("Outra", "outra@example.org")))
        assertEquals(cidadao, cidadaos.observarAtual().first())
        assertTrue(DemandaRepositoryImpl(banco.demandaDao(), relogio).cancelar("legado"))
        banco.close()

        val reaberto = abrir()
        assertEquals(cidadao, CidadaoRepositoryImpl(reaberto.cidadaoDao()).observarAtual().first())
        assertEquals(demanda("legado", "CANCELADA").copy(dataAlteracaoStatus = 1_000L, retencaoVerificacaoElapsed = 100L, retencaoVerificacaoBoot = 1), reaberto.demandaDao().buscarPorId("legado"))
        assertEquals(1, reaberto.demandaDao().listarTodas().size)
    }

    @Test
    fun atualizacaoAtomicaSoCancelaEstadosAtivosENuncaExcluiRegistros() = runBlocking {
        val banco = abrir()
        val repository = DemandaRepositoryImpl(banco.demandaDao(), relogio)
        val ativos = setOf(StatusDemanda.RECEBIDA, StatusDemanda.EM_ANALISE, StatusDemanda.EM_ANDAMENTO)
        StatusDemanda.entries.forEach { status -> banco.demandaDao().inserir(demanda(status.name, status.name)) }
        StatusDemanda.entries.forEach { status ->
            assertEquals(status.name, status in ativos, repository.cancelar(status.name))
            assertEquals(if (status in ativos) "CANCELADA" else status.name, banco.demandaDao().buscarPorId(status.name)?.status)
            assertFalse(repository.cancelar(status.name))
        }
        assertFalse(repository.cancelar("ausente"))
        assertEquals(StatusDemanda.entries.size, banco.demandaDao().listarTodas().size)
    }
}
