package com.example.ajudacidado.conta

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ajudacidado.data.local.*
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.data.remote.FirebaseAuthRepository
import com.example.ajudacidado.data.repository.*
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.AuthRepository
import com.example.ajudacidado.ui.*
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*

/** UI de produção com auth controlada explicitamente; SDK/serviço são testados em outra classe. */
class AppContaUiTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val store = ViewModelStore()
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val replica = ReplicaRoom(db, Relogio { Instante(1_800_000_000_000, 1000, 1) })
    @After fun fechar() { compose.runOnIdle { store.clear() }; db.close() }
    private fun abrir(auth: AuthRepository) {
        val vm = ContaViewModel(auth); store.put("conta", vm)
        compose.setContent { AjudaCidadãoTheme { AppAutenticado(vm) { uid ->
            DemandaContaRepository(uid, replica, { auth.usuario.value?.uid }) {}
        } } }
    }
    private fun clicar(texto: String) = compose.onNodeWithText(texto, substring = false).performScrollTo().performClick()
    private fun digitar(label: String, valor: String) = compose.onNodeWithText(label, substring = false).performScrollTo().performTextInput(valor)
    private fun aguardar(texto: String) = compose.waitUntil(10_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    @Test fun semProjetoFirebaseExibePendenciaENaoPermiteLoginSimulado() {
        abrir(FirebaseAuthRepository(null))
        compose.onNodeWithText("Firebase não configurado.", substring = true).assertIsDisplayed()
        compose.onNode(hasText("Entrar") and hasClickAction()).assertIsNotEnabled()
        compose.onNodeWithText("Olá,", substring = true).assertDoesNotExist()
    }
    @Test fun cadastroValidaConfirmaPerfilEditavelELogoutIsolaDemandasEntreContas() = runBlocking {
        val auth = object : AuthRepository {
            override val configurado = true
            override val usuario = MutableStateFlow<UsuarioConta?>(null)
            override suspend fun cadastrar(nome: String,email: String,senha: String) { usuario.value = UsuarioConta(email,nome,email) }
            override suspend fun entrar(email: String,senha: String) { usuario.value = UsuarioConta(email,"Bruno",email) }
            override suspend fun redefinir(email: String) {}
            override suspend fun atualizarNome(nome: String) { usuario.value = usuario.value!!.copy(nome = nome) }
            override fun sair() { usuario.value = null }
        }
        abrir(auth)
        clicar("Não possui conta? Cadastre-se")
        digitar("Nome","Ana"); digitar("E-mail","ana@example.org"); digitar("Senha","123456"); digitar("Confirmar senha","654321")
        clicar("Criar conta"); aguardar("A confirmação de senha não corresponde."); assertNull(auth.usuario.value)
        compose.onNodeWithText("Confirmar senha", substring = false).performTextReplacement("123456")
        clicar("Criar conta"); aguardar("Olá, Ana")
        replica.salvar("ana@example.org", Demanda("privada","Demanda privada A","Descrição",Categoria.OUTROS,Prioridade.MEDIA,StatusDemanda.RECEBIDA,null,1))
        db.demandaDao().inserir(DemandaEntity("legada","Demanda antiga para associar","Descrição","OUTROS","MEDIA","RECEBIDA",null,1))
        compose.onNodeWithText("Perfil", substring = false).performClick(); aguardar("Conta autenticada")
        compose.onNodeWithText("Nome", substring = false).performTextReplacement("Ana Silva")
        clicar("Salvar nome"); aguardar("Nome atualizado.")
        assertEquals("Ana Silva", auth.usuario.value!!.nome)
        compose.onAllNodesWithText("Ana Silva", substring = false).onFirst().performScrollTo().assertIsDisplayed()
        clicar("Associar demandas antigas")
        compose.onNodeWithText("Confirmar associação").assertIsNotEnabled()
        assertNotNull(db.demandaDao().buscarPorId("legada"))
        compose.onNodeWithText("Demanda antiga para associar").performClick()
        compose.onNodeWithText("Confirmar associação").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Associar demandas antigas").fetchSemanticsNodes().isEmpty() }
        assertNull(db.demandaDao().buscarPorId("legada"))
        assertNotNull(replica.dao.buscar("ana@example.org","legada"))
        clicar("Sair"); aguardar("Esqueci minha senha")
        assertEquals(2, replica.dao.listar("ana@example.org").size)
        digitar("E-mail","bruno@example.org"); digitar("Senha","123456")
        compose.onNode(hasText("Entrar") and hasClickAction()).performScrollTo().performClick()
        aguardar("Olá, Bruno"); compose.onNodeWithText("Demandas", substring = false).performClick()
        compose.onNodeWithText("Ainda não há demandas").assertIsDisplayed()
        compose.onNodeWithText("Demanda privada A").assertDoesNotExist()
        assertEquals(2, replica.pendentes("ana@example.org").size)
        assertTrue(replica.dao.listar("bruno@example.org").isEmpty())
    }
}
