package com.example.ajudacidado

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.example.ajudacidado.ui.TelaCadastroDemanda
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FormularioDemandaUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun impedeDoisRegistrosEnquantoPersistenciaEstaPendenteEPermiteRetryAposFalha() {
        var chamadas = 0
        var concluir: ((Boolean) -> Unit)? = null
        compose.setContent { AjudaCidadãoTheme { TelaCadastroDemanda(onSalvar = { _, _, _, _, callback -> chamadas++; concluir = callback }) } }
        compose.onNodeWithText("Título", substring = false).performTextInput("Demanda válida")
        compose.onNodeWithText("Descrição", substring = false).performTextInput("Descrição válida")
        closeSoftKeyboard()
        compose.onNodeWithText("Registrar demanda").performScrollTo().performClick()
        compose.onNodeWithText("Salvando…").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(1, chamadas); concluir!!(false) }
        compose.onNodeWithText("Não foi possível registrar a demanda. Tente novamente.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Registrar demanda").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(2, chamadas) }
    }
}
