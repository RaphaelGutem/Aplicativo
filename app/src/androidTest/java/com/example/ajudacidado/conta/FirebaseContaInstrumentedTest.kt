package com.example.ajudacidado.conta

import android.os.Build
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ajudacidado.data.local.*
import com.example.ajudacidado.data.local.entity.*
import com.example.ajudacidado.data.remote.*
import com.example.ajudacidado.data.repository.*
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.usecase.*
import com.google.firebase.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import org.junit.*
import org.junit.Assert.*
import java.util.UUID

/** SDKs reais + serviços oficiais locais. Exige Auth9099/Firestore8080, projeto demo. */
class FirebaseContaInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val apps = mutableListOf<FirebaseApp>()
    private val repos = mutableListOf<FirebaseAuthRepository>()
    private val bancos = mutableListOf<AppDatabase>()
    private val nomes = mutableListOf<String>()
    private val senha = "SenhaDeTeste123!"
    private val tempo = Relogio { Instante(1_800_000_000_000, 1_000, 1) }

    private val hostEmulador = if (
        Build.FINGERPRINT.contains("generic") ||
        Build.FINGERPRINT.contains("emulator") ||
        Build.MODEL.contains("Emulator") ||
        Build.MODEL.contains("Android SDK built for")
    ) "10.0.2.2" else "127.0.0.1"

    private fun app(nome: String = "teste-" + UUID.randomUUID()): FirebaseApp {
        val base = FirebaseApp.getInstance().options
        return FirebaseApp.initializeApp(
            context,
            FirebaseOptions.Builder(base)
                .setProjectId("demo-voz-cidada")
                .build(),
            nome
        ).also { apps += it }
    }

    private fun auth(a: FirebaseApp) = FirebaseAuth.getInstance(a).also {
        it.useEmulator(hostEmulador, 9099)
    }

    private fun fs(a: FirebaseApp) = FirebaseFirestore.getInstance(a).also {
        it.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()
        it.useEmulator(hostEmulador, 8080)
    }

    private fun banco(): AppDatabase {
        val nome = "conta-${UUID.randomUUID()}.db"; nomes += nome
        return Room.databaseBuilder(context, AppDatabase::class.java, nome)
            .addMigrations(DatabaseProvider.MIGRATION_4_5).build().also { bancos += it }
    }

    private fun email() = "teste-${UUID.randomUUID()}@example.org"
    private fun demanda(id: String = UUID.randomUUID().toString()) = Demanda(
        id, "Relato de teste", "Descrição de teste",
        Categoria.OUTROS, Prioridade.MEDIA, StatusDemanda.RECEBIDA, null, 1_800_000_000_000
    )

    private fun repositorio(a: FirebaseAuth) = FirebaseAuthRepository(a).also { repos += it }

    private suspend fun falha(codigo: ErroConta, bloco: suspend () -> Unit) {
        try {
            bloco(); fail("Esperada rejeição")
        } catch (e: FalhaConta) {
            assertEquals(codigo, e.codigo)
        }
    }

    private suspend fun negado(bloco: suspend () -> Unit) {
        try {
            bloco(); fail("Regras deveriam negar")
        } catch (e: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.code)
        }
    }

    @After
    fun fechar() = runBlocking {
        repos.forEach { it.fechar() }
        bancos.forEach { it.close() }
        apps.forEach { a ->
            FirebaseAuth.getInstance(a).signOut()
            try {
                FirebaseFirestore.getInstance(a).terminate().await()
            } catch (_: Exception) {
            }
            a.delete()
        }
        nomes.forEach { context.deleteDatabase(it) }
    }

    @Test
    fun cadastroLoginErrosPerfilRedefinicaoESessaoPersistida() = runBlocking {
        val nome = "sessao-${UUID.randomUUID()}"; val primeiro = app(nome)
        val sdk = auth(primeiro); val repo = repositorio(sdk); val uc = ContaUseCases(repo); val email = email()
        falha(ErroConta.EMAIL) { repo.cadastrar("Ana", "endereco-invalido", senha) }
        uc.cadastrar("Ana Teste", email, senha, senha)
        val uid = requireNotNull(repo.usuario.value).uid
        assertEquals("Ana Teste", repo.usuario.value!!.nome)
        uc.atualizarNome("Ana Atualizada"); assertEquals("Ana Atualizada", repo.usuario.value!!.nome)
        repo.fechar(); repos.remove(repo)
        apps.remove(primeiro); primeiro.delete()
        val segundo = app(nome); val restaurado = repositorio(auth(segundo))
        assertEquals(uid, restaurado.usuario.value!!.uid)
        assertEquals("Ana Atualizada", restaurado.usuario.value!!.nome)
        restaurado.sair(); assertNull(restaurado.usuario.value)
        val casos = ContaUseCases(restaurado)
        falha(ErroConta.CREDENCIAIS) { casos.entrar(email, "incorreta") }
        falha(ErroConta.CREDENCIAIS) { casos.entrar(email(), senha) }
        falha(ErroConta.EMAIL_EM_USO) { casos.cadastrar("Ana", email, senha, senha) }
        casos.entrar(email, senha); assertEquals(uid, restaurado.usuario.value!!.uid)
        casos.redefinir(email); casos.redefinir(email()) // não revela existência
    }

    @Test
    fun doisDispositivosRecuperamAtualizamExcluemESaoIdempotentes() = runBlocking {
        val app1 = app(); val sdk1 = auth(app1); val repo1 = repositorio(sdk1); val fs1 = fs(app1)
        val endereco = email(); ContaUseCases(repo1).cadastrar("Ana", endereco, senha, senha)
        val uid = repo1.usuario.value!!.uid
        val app2 = app(); val sdk2 = auth(app2); val repo2 = repositorio(sdk2); val fs2 = fs(app2)
        ContaUseCases(repo2).entrar(endereco, senha)
        val db1 = banco(); val db2 = banco()
        val local1 = ReplicaRoom(db1, tempo); val local2 = ReplicaRoom(db2, tempo)
        val r1 = DemandaContaRepository(uid, local1, { repo1.usuario.value?.uid }) {}
        val r2 = DemandaContaRepository(uid, local2, { repo2.usuario.value?.uid }) {}
        val nuvem1 = FirestoreDemandas(fs1, sdk1); val nuvem2 = FirestoreDemandas(fs2, sdk2)
        val sync1 = SincronizarDemandasUseCase(local1, nuvem1) { repo1.usuario.value?.uid }
        val sync2 = SincronizarDemandasUseCase(local2, nuvem2) { repo2.usuario.value?.uid }
        val original = demanda()
        fs1.disableNetwork().await()
        r1.registrar(original)
        assertEquals(1, r1.listarTodas().size); assertEquals(1, local1.pendentes(uid).size)
        fs1.enableNetwork().await()
        val pendente = local1.pendentes(uid).single()
        val enviado = nuvem1.enviar(pendente)
        val repetido = nuvem1.enviar(pendente)
        assertFalse(repetido.conflito); assertEquals(enviado.remoto.versao, repetido.remoto.versao)
        // Simula queda após commit remoto e antes do ack local.
        assertTrue(sync1(uid)); assertTrue(local1.pendentes(uid).isEmpty())
        assertTrue(sync2(uid)); assertEquals(listOf(original.id), r2.listarTodas().map { it.id })
        r2.registrar(original.copy(titulo = "Atualizada no dispositivo 2"))
        assertTrue(sync2(uid)); assertTrue(sync1(uid))
        assertEquals("Atualizada no dispositivo 2", r1.buscarPorId(original.id)!!.titulo)
        assertTrue(r2.cancelar(original.id)); assertTrue(sync2(uid)); assertTrue(sync1(uid))
        assertEquals(StatusDemanda.CANCELADA, r1.buscarPorId(original.id)!!.status)
        assertTrue(r2.excluir(original.id)); assertTrue(sync2(uid)); assertTrue(sync1(uid))
        assertTrue(r1.listarTodas().isEmpty()); assertTrue(r2.listarTodas().isEmpty())
        val remoto = nuvem1.listar(uid).single()
        assertNull(remoto.demanda); assertEquals(1, nuvem2.listar(uid).size)
        assertTrue(sync1(uid)); assertTrue(r1.listarTodas().isEmpty())
    }

    @Test
    fun conflitosNaoSobrescrevemEMantemResolucaoExplicita() = runBlocking {
        val a = app(); val sdk = auth(a); val db = fs(a); val repo = repositorio(sdk)
        ContaUseCases(repo).cadastrar("Ana", email(), senha, senha); val uid = repo.usuario.value!!.uid
        val local = ReplicaRoom(banco(), tempo); val r = DemandaContaRepository(uid, local, { uid }) {}
        val nuvem = FirestoreDemandas(db, sdk); val sync = SincronizarDemandasUseCase(local, nuvem) { uid }
        val original = demanda(); r.registrar(original); assertTrue(sync(uid))
        val remotoAntes = nuvem.listar(uid).single()
        r.registrar(original.copy(titulo = "Edição local"))
        val outra = AlteracaoPendente(
            uid, original.id, UUID.randomUUID().toString(),
            remotoAntes.versao, remotoAntes.demanda!!.copy(titulo = "Edição remota")
        )
        assertFalse(nuvem.enviar(outra).conflito); assertTrue(sync(uid))
        assertNotNull(local.dao.pendencias(uid).single().conflitoJson)
        assertEquals("Edição local", r.buscarPorId(original.id)!!.titulo)
        r.resolver(original.id, false); assertEquals("Edição remota", r.buscarPorId(original.id)!!.titulo)
        assertTrue(local.pendentes(uid).isEmpty())
        r.registrar(original.copy(titulo = "Manter local"))
        val versao = nuvem.listar(uid).single()
        nuvem.enviar(AlteracaoPendente(uid, original.id, UUID.randomUUID().toString(), versao.versao, null))
        assertTrue(sync(uid)); r.resolver(original.id, true)
        val copia = r.listarTodas().single(); assertNotEquals(original.id, copia.id)
        assertEquals("Manter local", copia.titulo); assertTrue(sync(uid))
        assertEquals(2, nuvem.listar(uid).size)
    }

    @Test
    fun regrasBloqueiamAnonimoOutraContaTrocaOwnerVersaoInvalidaEDeleteFisico() = runBlocking {
        val a = app(); val sdk = auth(a); val db = fs(a); val repo = repositorio(sdk)
        ContaUseCases(repo).cadastrar("A", email(), senha, senha)
        val uidA = repo.usuario.value!!.uid; val id = UUID.randomUUID().toString()
        val ref = db.collection("users").document(uidA).collection("demands").document(id)
        val nuvem = FirestoreDemandas(db, sdk)
        nuvem.enviar(AlteracaoPendente(uidA, id, "primeira", 0, demanda(id)))
        negado {
            ref.set(
                DocumentoDemanda.mapa(VersaoRemota(uidA, id, 2, "texto-invalido", 1, demanda(id).copy(titulo = "   "))) +
                        mapOf("atualizadoEm" to FieldValue.serverTimestamp())
            ).await()
        }
        negado { ref.update("ownerUid", "B").await() }
        negado { ref.update("versao", 8).await() }
        negado {
            ref.set(
                DocumentoDemanda.mapa(VersaoRemota(uidA, id, 2, "renovar-data", 1, demanda(id).copy(dataAlteracaoStatus = 9))) +
                        mapOf("atualizadoEm" to FieldValue.serverTimestamp())
            ).await()
        }
        negado { ref.delete().await() }
        negado { db.collection("users").document(uidA).set(mapOf("senha" to "proibida")).await() }
        val b = app(); val sdkB = auth(b); val dbB = fs(b); val repoB = repositorio(sdkB)
        ContaUseCases(repoB).cadastrar("B", email(), senha, senha)
        val alvo = dbB.collection("users").document(uidA).collection("demands").document(id)
        negado { alvo.get(Source.SERVER).await() }
        negado {
            alvo.set(
                DocumentoDemanda.mapa(VersaoRemota(uidA, id, 2, "roubo", 1, demanda(id))) +
                        mapOf("atualizadoEm" to FieldValue.serverTimestamp())
            ).await()
        }
        repoB.sair()
        negado { alvo.get(Source.SERVER).await() }
    }
}