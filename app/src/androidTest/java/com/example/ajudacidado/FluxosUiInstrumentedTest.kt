package com.example.ajudacidado

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.repository.CidadaoRepository
import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.ui.CidadaoViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.ajudacidado.ui.DemandaViewModel
import com.example.ajudacidado.ui.NovaDemandaViewModel
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FluxosUiInstrumentedTest {
    @get:Rule val compose = createComposeRule()
    private val repository = RepositorioDeTeste()

    @Before
    fun iniciar() {
        val viewModel = DemandaViewModel(repository)
        val perfil = MutableStateFlow<Cidadao?>(null)
        val cidadaoRepository = object : CidadaoRepository {
            override fun observarAtual() = perfil
            override suspend fun cadastrar(cidadao: Cidadao): Boolean {
                if (perfil.value != null) return false
                perfil.value = cidadao
                return true
            }
        }
        val cidadaoViewModel = CidadaoViewModel(cidadaoRepository)
        compose.setContent { AjudaCidadãoTheme { AppVozCidada(viewModel, cidadaoViewModel, NovaDemandaViewModel(null)) } }
    }

    @Test
    fun redefinicaoValidaCampoEExplicaLimiteSomenteAoContinuar() {
        compose.onNodeWithText("Esqueci minha senha").performClick()
        compose.onNodeWithText("Redefinir senha").assertIsDisplayed()
        compose.onNodeWithText("Continuar").performClick()
        compose.onNodeWithText("Informe seu e-mail ou usuário.").assertIsDisplayed()
        compose.onNodeWithText("E-mail ou usuário").performTextInput("   ")
        compose.onNodeWithText("Informe seu e-mail ou usuário.").assertIsDisplayed()
        compose.onNodeWithText("E-mail ou usuário").performTextReplacement("yuri")
        compose.onNodeWithText("Informe seu e-mail ou usuário.").assertDoesNotExist()
        val orientacao = "No MVP demonstrativo não há envio de e-mail nem alteração de senha. Nenhuma solicitação foi enviada."
        compose.onNodeWithText(orientacao).assertDoesNotExist()
        closeSoftKeyboard()
        compose.onNodeWithText("Continuar").performScrollTo().performClick()
        compose.onNodeWithText(orientacao).performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.onNodeWithText("Esqueci minha senha").assertIsDisplayed()
    }

    @Test
    fun loginValidaCamposEPermiteAbrirPerfilESair() {
        compose.onNode(hasText("Entrar") and hasClickAction()).performClick()
        compose.onNodeWithText("Informe sua senha.").assertIsDisplayed()
        entrar()
        compose.onNodeWithText("Olá, Yuri").assertIsDisplayed()
        compose.onNodeWithText("Minhas\ndemandas").assertIsDisplayed()
        compose.onNodeWithText("Acompanhar").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Perfil", substring = false).performClick()
        compose.onNodeWithText("Cidadão demonstrativo").assertIsDisplayed()
        compose.onNodeWithText("Sair").performClick()
        compose.onNodeWithText("Esqueci minha senha").assertIsDisplayed()
    }

    @Test
    fun cadastroBloqueiaBrancosESalvaDemandaQueAbreEmDetalhes() {
        entrar()
        compose.onNodeWithText("Demandas", substring = false).performClick()
        compose.onNodeWithText("Ainda não há demandas").assertIsDisplayed()
        compose.onNodeWithText("Nova demanda", substring = false).performClick()
        compose.onNodeWithText("Registrar demanda").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Título", substring = false).performScrollTo().performTextInput("Teste UI de demanda")
        compose.onNodeWithText("Descrição", substring = false).performTextInput("   ")
        closeSoftKeyboard()
        compose.onNodeWithText("Registrar demanda").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Descrição", substring = false).performScrollTo().performTextReplacement("Relato de teste do fluxo de cadastro")
        closeSoftKeyboard()
        compose.onNodeWithText("Registrar demanda").performScrollTo().performClick()
        compose.onNodeWithText("Teste UI de demanda").performScrollTo().performClick()
        compose.onNodeWithText("Detalhes da demanda").assertIsDisplayed()
        compose.onNodeWithText("Voltar", substring = false).performClick()
        compose.onNodeWithText("Minhas demandas").assertIsDisplayed()
        compose.runOnIdle { assertEquals(1, repository.demandas.size) }
    }

    @Test
    fun cadastroCidadaoValidaESalvaPerfilLocalExibidoNaHomeEPerfil() {
        compose.onNodeWithText("Não possui conta? Cadastre-se").performClick()
        compose.onNodeWithText("Cadastrar perfil local").performScrollTo().performClick()
        compose.onNodeWithText("Informe seu nome.").assertIsDisplayed()
        compose.onNodeWithText("Informe um e-mail válido.").assertIsDisplayed()
        compose.onNodeWithText("Nome", substring = false).performTextInput("Ana Teste")
        compose.onNodeWithText("E-mail", substring = false).performTextInput("ana@example.org")
        closeSoftKeyboard()
        compose.onNodeWithText("Cadastrar perfil local").performScrollTo().performClick()
        compose.onNodeWithText("Perfil local cadastrado. Seus dados estarão disponíveis na tela Perfil.").assertIsDisplayed()
        compose.onNodeWithText("Voltar ao login").performClick()
        entrar()
        compose.onNodeWithText("Olá, Ana").assertIsDisplayed()
        compose.onNodeWithText("Perfil", substring = false).performClick()
        compose.onNodeWithText("Ana Teste").assertIsDisplayed()
        compose.onNodeWithText("ana@example.org").assertIsDisplayed()
    }

    @Test
    fun cancelamentoExigeConfirmacaoEAtualizaDetalheELista() {
        repository.demandas += Demanda(
            "cancelar", "Demanda para cancelar", "Descrição de teste",
            com.example.ajudacidado.domain.model.Categoria.OUTROS,
            com.example.ajudacidado.domain.model.Prioridade.MEDIA, StatusDemanda.RECEBIDA, null, 1L
        )
        entrar()
        compose.onNodeWithText("Demandas", substring = false).performClick()
        compose.onNodeWithText("Demanda para cancelar").performScrollTo().performClick()
        compose.onNodeWithText("Cancelar demanda").performScrollTo().performClick()
        compose.onNodeWithText("Manter demanda").performClick()
        compose.runOnIdle { assertEquals(StatusDemanda.RECEBIDA, repository.demandas.single().status) }
        compose.onNodeWithText("Cancelar demanda").performScrollTo().performClick()
        compose.onNodeWithText("Confirmar cancelamento").performClick()
        compose.onNodeWithText("Status: Cancelada").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Cancelar demanda").assertDoesNotExist()
        compose.onNodeWithText("Voltar", substring = false).performScrollTo().performClick()
        compose.onNodeWithText("Cancelada", substring = false).assertIsDisplayed()
        compose.runOnIdle { assertEquals(1, repository.demandas.size) }
    }

    private fun entrar() {
        compose.onNodeWithText("E-mail ou usuário").performTextInput("yuri")
        compose.onNodeWithText("Senha", substring = false).performTextInput("demo")
        closeSoftKeyboard()
        compose.onNode(hasText("Entrar") and hasClickAction()).performClick()
    }

    private class RepositorioDeTeste : DemandaRepository {
        override suspend fun limparExpiradas() = 0
        val demandas = mutableListOf<Demanda>()
        override suspend fun registrar(demanda: Demanda) { demandas += demanda }
        override suspend fun buscarPorId(id: String) = demandas.firstOrNull { it.id == id }
        override suspend fun listarTodas() = demandas.toList()
        override suspend fun cancelar(id: String): Boolean {
            val indice = demandas.indexOfFirst { it.id == id && it.status.podeCancelar() }
            if (indice < 0) return false
            demandas[indice] = demandas[indice].copy(status = StatusDemanda.CANCELADA)
            return true
        }
    }
}
