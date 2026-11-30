package com.example.ajudacidado

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ajudacidado.data.local.AppDatabase
import com.example.ajudacidado.data.repository.*
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.ui.*
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import java.util.UUID

/** UI -> ViewModel -> Use Case -> Repository -> arquivo Room real e isolado. */
class FluxosRoomE2ETest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nomeBanco = "e2e-${UUID.randomUUID()}.db"
    private lateinit var banco: AppDatabase
    private val store = ViewModelStore()
    private val relogio = Relogio { Instante(1_800_000_000_000, 1000, 1) }

    @Before fun iniciarBanco() { banco = Room.databaseBuilder(context, AppDatabase::class.java, nomeBanco).build() }
    @After fun encerrar() {
        compose.runOnIdle { store.clear() }
        banco.close()
        context.deleteDatabase(nomeBanco)
    }

    private fun abrirUi(assistente: AssistenteDemanda? = null) {
        val demandas = DemandaViewModel(DemandaRepositoryImpl(banco.demandaDao(), relogio))
        val cidadao = CidadaoViewModel(CidadaoRepositoryImpl(banco.cidadaoDao()))
        val nova = NovaDemandaViewModel(assistente)
        store.put("demandas", demandas); store.put("cidadao", cidadao); store.put("nova", nova)
        compose.setContent { AjudaCidadãoTheme { AppVozCidada(demandas, cidadao, nova) } }
    }

    private fun aguardarTexto(texto: String) {
        compose.waitUntil(10_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun entrar() {
        compose.onNodeWithText("E-mail ou usuário").performTextInput("demo")
        compose.onNodeWithText("Senha", substring = false).performTextInput("demo")
        closeSoftKeyboard()
        compose.onNode(hasText("Entrar") and hasClickAction()).performClick()
    }

    @Test fun perfilCadastroBuscaFiltrosDetalhesCancelamentoEReaberturaComRoomReal() = runBlocking {
        abrirUi()
        compose.onNodeWithText("Não possui conta? Cadastre-se").performClick()
        compose.onNodeWithText("Nome", substring = false).performTextInput("Ana E2E")
        compose.onNodeWithText("E-mail", substring = false).performTextInput("ana.e2e@example.org")
        closeSoftKeyboard()
        compose.onNodeWithText("Cadastrar perfil local").performScrollTo().performClick()
        aguardarTexto("Voltar ao login")
        compose.onNodeWithText("Voltar ao login").performClick()
        entrar()
        aguardarTexto("Olá, Ana")
        compose.onNodeWithText("Nova demanda", substring = false).performClick()
        compose.onNodeWithText("Título", substring = false).performScrollTo().performTextInput("Relato E2E Room")
        compose.onNodeWithText("Descrição", substring = false).performTextInput("Problema relatado no banco real de teste")
        closeSoftKeyboard()
        compose.onNodeWithText("Registrar demanda").performScrollTo().performClick()
        aguardarTexto("Relato E2E Room")
        assertEquals(1, banco.demandaDao().listarTodas().size)
        compose.onNodeWithText("Buscar demanda").performTextInput("inexistente")
        compose.onNodeWithText("Nenhum resultado").assertIsDisplayed()
        compose.onNodeWithText("Buscar demanda").performTextReplacement("e2e")
        closeSoftKeyboard()
        compose.onNodeWithText("Categorias", substring = false).performClick()
        compose.onNodeWithText("Saúde", substring = false).performClick()
        compose.onNodeWithText("Nenhum resultado").assertIsDisplayed()
        compose.onNodeWithText("Saúde", substring = false).performClick()
        compose.onNodeWithText("Todas as categorias").performClick()
        compose.onNodeWithText("Status", substring = false).performClick()
        compose.onNode(hasText("Recebida") and hasAnyAncestor(isPopup())).performClick()
        compose.onNodeWithText("Relato E2E Room").performScrollTo().performClick()
        compose.onNodeWithText("Cancelar demanda").performScrollTo().performClick()
        compose.onNodeWithText("Manter demanda").performClick()
        assertEquals("RECEBIDA", banco.demandaDao().listarTodas().single().status)
        compose.onNodeWithText("Cancelar demanda").performScrollTo().performClick()
        compose.onNodeWithText("Confirmar cancelamento").performClick()
        aguardarTexto("Status: Cancelada")
        compose.onNodeWithText("Cancelar demanda").assertDoesNotExist()
        compose.runOnIdle { store.clear() }
        banco.close()
        banco = Room.databaseBuilder(context, AppDatabase::class.java, nomeBanco).build()
        assertEquals("CANCELADA", banco.demandaDao().listarTodas().single().status)
        assertEquals(Cidadao("Ana E2E", "ana.e2e@example.org"), CidadaoRepositoryImpl(banco.cidadaoDao()).observarAtual().first())
    }

    @Test fun chatComServicoControladoExigeRevisaoECliqueAntesDePersistir() = runBlocking {
        // Test double explícito: valida o fluxo, não a qualidade de uma IA real.
        var chamadas = 0
        abrirUi(AssistenteDemanda {
            chamadas++
            if (chamadas == 1) RespostaAssistente("Pode detalhar a situação?")
            else RespostaAssistente("Confira o resumo", RascunhoDemanda("Buraco relatado", "Buraco na via informado pelo cidadão", Categoria.INFRAESTRUTURA))
        })
        entrar()
        compose.onNodeWithText("Nova demanda", substring = false).performClick()
        compose.onNodeWithText("Permitir envio das mensagens").performScrollTo().performClick()
        compose.onNodeWithText("Descreva o problema").performTextInput("Buraco na via")
        closeSoftKeyboard()
        compose.onNodeWithText("Enviar mensagem").performScrollTo().performClick()
        aguardarTexto("Pode detalhar a situação?")
        assertTrue(banco.demandaDao().listarTodas().isEmpty())
        compose.onNodeWithText("Descreva o problema").performScrollTo().performTextInput("A situação atrapalha a passagem. Não informo localização.")
        closeSoftKeyboard()
        compose.onNodeWithText("Enviar mensagem").performScrollTo().performClick()
        aguardarTexto("Revisar e corrigir dados")
        compose.onNodeWithText("Revisar e corrigir dados").performScrollTo().performClick()
        assertTrue(banco.demandaDao().listarTodas().isEmpty())
        compose.onNodeWithText("Título", substring = false).performScrollTo().performTextReplacement("Relato revisado")
        closeSoftKeyboard()
        compose.onNodeWithText("Registrar demanda").performScrollTo().performClick()
        aguardarTexto("Relato revisado")
        val salva = banco.demandaDao().listarTodas().single()
        assertEquals("Relato revisado", salva.titulo)
        assertEquals("RECEBIDA", salva.status)
        assertNull(salva.localizacao)
        assertTrue(salva.id.isNotBlank())
        assertEquals(2, chamadas)
    }
}
