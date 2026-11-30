package com.example.ajudacidado.conta

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ajudacidado.data.local.*
import com.example.ajudacidado.data.local.entity.*
import com.example.ajudacidado.data.repository.*
import com.example.ajudacidado.domain.model.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.util.UUID

class ReplicaRoomInstrumentedTest {
    @Test fun conflitoComCancelamentoRemotoMantemHistoricoECriaCopiaExplicita() = runBlocking {
        val replica = ReplicaRoom(abrir(), Relogio { agora })
        val original = demanda(); replica.salvar("A", original)
        replica.receber("A", listOf(VersaoRemota("A",original.id,2,"outro-dispositivo",agora.paredeMillis,
            original.copy(status = StatusDemanda.CANCELADA))))
        assertEquals(StatusDemanda.RECEBIDA, replica.listar("A").single().status)
        replica.resolver("A",original.id,true)
        assertEquals(StatusDemanda.CANCELADA, replica.buscar("A",original.id)!!.status)
        val copia = replica.listar("A").single { it.id != original.id }
        assertEquals(StatusDemanda.RECEBIDA,copia.status); assertEquals(original.titulo,copia.titulo)
        assertEquals(copia.id,replica.pendentes("A").single().id)
    }
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nome = "replica-${UUID.randomUUID()}.db"
    private var db: AppDatabase? = null
    private var agora = Instante(1_800_000_000_000, 1000, 1)
    private fun abrir(): AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, nome)
        .addMigrations(DatabaseProvider.MIGRATION_4_5).build().also { db = it }
    private fun demanda(id: String = "igual") = Demanda(id, "Título", "Descrição", Categoria.OUTROS, Prioridade.MEDIA,
        StatusDemanda.RECEBIDA, null, agora.paredeMillis)
    @After fun limpar() { db?.close(); context.deleteDatabase(nome) }
    @Test fun migracaoQuatroCincoPreservaDemandaPerfilESemDonoAteConfirmar() = runBlocking {
        context.openOrCreateDatabase(nome, Context.MODE_PRIVATE, null).use { antiga ->
            antiga.execSQL("CREATE TABLE demandas (id TEXT NOT NULL PRIMARY KEY, titulo TEXT NOT NULL, descricao TEXT NOT NULL, categoria TEXT NOT NULL, prioridade TEXT NOT NULL, status TEXT NOT NULL, localizacao TEXT, dataCriacao INTEGER NOT NULL, dataAlteracaoStatus INTEGER, retencaoAcumuladaMillis INTEGER NOT NULL DEFAULT 0, retencaoVerificacaoElapsed INTEGER, retencaoVerificacaoBoot INTEGER)")
            antiga.execSQL("INSERT INTO demandas VALUES ('legado','Relato antigo','Descrição','OUTROS','MEDIA','RECEBIDA',NULL,1000,NULL,0,NULL,NULL)")
            antiga.execSQL("CREATE TABLE cidadaos (id INTEGER NOT NULL PRIMARY KEY,nome TEXT NOT NULL,email TEXT NOT NULL)")
            antiga.execSQL("INSERT INTO cidadaos VALUES (1,'Ana local','ana@example.org')")
            antiga.version = 4
        }
        val banco = abrir(); val replica = ReplicaRoom(banco, Relogio { agora })
        assertNotNull(banco.demandaDao().buscarPorId("legado"))
        assertTrue(replica.dao.listar("A").isEmpty())
        assertEquals(1, replica.migrarLegadas("A", listOf("legado")))
        assertNull(banco.demandaDao().buscarPorId("legado"))
        assertEquals(0, replica.migrarLegadas("B", listOf("legado")))
        assertTrue(replica.dao.listar("B").isEmpty())
        assertEquals("Relato antigo", replica.dao.listar("A").single().registro.titulo)
        assertEquals(1, replica.pendentes("A").size)
        banco.close()
        val reaberto = abrir()
        assertEquals("A", reaberto.contaDemandaDao().listar("A").single().ownerUid)
        reaberto.openHelper.readableDatabase.query("SELECT nome FROM cidadaos").use { c -> assertTrue(c.moveToFirst()); assertEquals("Ana local", c.getString(0)) }
    }
    @Test fun mesmaIdEntreContasNaoColideERepositoriosNegamSessaoTrocada() = runBlocking {
        val replica = ReplicaRoom(abrir(), Relogio { agora }); var uid: String? = "A"
        val a = DemandaContaRepository("A", replica, { uid }) {}; val b = DemandaContaRepository("B", replica, { uid }) {}
        a.registrar(demanda()); uid = "B"; b.registrar(demanda().copy(titulo = "Título B"))
        assertEquals("Título B", b.listarTodas().single().titulo)
        try { a.listarTodas(); fail() } catch (_: IllegalStateException) { }
        assertEquals("Título", replica.dao.listar("A").single().registro.titulo)
        uid = null
        try { b.registrar(demanda()); fail() } catch (_: IllegalStateException) { }
        assertEquals(1, replica.pendentes("A").size); assertEquals(1, replica.pendentes("B").size)
    }
    @Test fun filaESalvamentoSaoAtomicosEMigracaoComColisaoDesfazTudo() = runBlocking {
        val banco = abrir(); val replica = ReplicaRoom(banco, Relogio { agora })
        replica.salvar("A", demanda("dois"))
        for (id in listOf("um","dois")) banco.demandaDao().inserir(DemandaEntity(id,"Antiga","Descrição","OUTROS","MEDIA","RECEBIDA",null,1))
        try { replica.migrarLegadas("A", listOf("um","dois")); fail() } catch (_: IllegalStateException) { }
        assertEquals(2, banco.demandaDao().listarTodas().size)
        assertNull(replica.dao.buscar("A", "um")); assertEquals(1, replica.pendentes("A").size)
    }
    @Test fun ackAntigoNaoApagaEdicaoPosteriorENaoRebaixaVersao() = runBlocking {
        val replica = ReplicaRoom(abrir(), Relogio { agora })
        val original = demanda(); replica.salvar("A", original); val enviada = replica.pendentes("A").single()
        replica.salvar("A", original.copy(titulo = "Mais recente"))
        replica.confirmar(enviada, VersaoRemota("A",original.id,1,enviada.mutacao,agora.paredeMillis,original))
        val pendente = replica.pendentes("A").single()
        assertNotEquals(enviada.mutacao, pendente.mutacao); assertEquals(1L, pendente.versaoBase)
        assertEquals("Mais recente", pendente.demanda!!.titulo)
        replica.confirmar(pendente, VersaoRemota("A",original.id,2,pendente.mutacao,agora.paredeMillis,pendente.demanda))
        assertTrue(replica.pendentes("A").isEmpty())
        replica.confirmar(enviada, VersaoRemota("A",original.id,1,enviada.mutacao,agora.paredeMillis,original))
        assertEquals(2L, replica.dao.listar("A").single().versaoRemota)
    }
    @Test fun falhaRepeticaoAusenciaERecebimentoDeOutraContaNaoApagamDados() = runBlocking {
        val replica = ReplicaRoom(abrir(), Relogio { agora })
        val original = demanda(); replica.salvar("A", original); val pendente = replica.pendentes("A").single()
        replica.falha(pendente); assertTrue(replica.dao.pendencias("A").single().falha)
        replica.receber("A", emptyList()); assertEquals(1, replica.dao.listar("A").size)
        try { replica.receber("A", listOf(VersaoRemota("B","igual",1,"m",1,original))); fail() } catch (_: IllegalArgumentException) { }
        assertEquals(1, replica.dao.listar("A").size)
        assertEquals(1, replica.pendentes("A").size)
    }
    @Test fun retencaoOfflineDeletaSomenteElegiveisEMantemFilaDoUidOriginal() = runBlocking {
        val replica = ReplicaRoom(abrir(), Relogio { agora })
        replica.salvar("A", demanda("cancelada").copy(status = StatusDemanda.CANCELADA))
        replica.salvar("B", demanda("recusada").copy(status = StatusDemanda.RECUSADA))
        replica.salvar("A", demanda("ativa"))
        agora = agora.copy(paredeMillis = agora.paredeMillis + 86_399_999, decorridoMillis = agora.decorridoMillis + 86_399_999)
        assertEquals(0, replica.limparTodas())
        agora = agora.copy(paredeMillis = agora.paredeMillis + 1, decorridoMillis = agora.decorridoMillis + 1)
        assertEquals(2, replica.limparTodas()); assertEquals(0, replica.limparTodas())
        assertEquals(listOf("ativa"), replica.dao.listar("A").map { it.registro.id })
        assertTrue(replica.dao.listar("B").isEmpty())
        assertNull(replica.pendentes("A").first { it.id == "cancelada" }.demanda)
        assertNull(replica.pendentes("B").single().demanda)
    }
}
