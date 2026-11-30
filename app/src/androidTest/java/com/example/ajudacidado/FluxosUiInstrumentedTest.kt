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
import com.example.ajudacidado.ui.DemandaViewModel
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
        compose.setContent { AjudaCidadãoTheme { AppVozCidada(viewModel) } }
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
        compose.onNodeWithText("Acompanhar").assertIsDisplayed()
        compose.onNodeWithContentDescription("Perfil").performClick()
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

    private fun entrar() {
        compose.onNodeWithText("E-mail ou usuário").performTextInput("yuri")
        compose.onNodeWithText("Senha", substring = false).performTextInput("demo")
        closeSoftKeyboard()
        compose.onNode(hasText("Entrar") and hasClickAction()).performClick()
    }

    private class RepositorioDeTeste : DemandaRepository {
        val demandas = mutableListOf<Demanda>()
        override suspend fun registrar(demanda: Demanda) { demandas += demanda }
        override suspend fun buscarPorId(id: String) = demandas.firstOrNull { it.id == id }
        override suspend fun listarTodas() = demandas.toList()
    }
}
