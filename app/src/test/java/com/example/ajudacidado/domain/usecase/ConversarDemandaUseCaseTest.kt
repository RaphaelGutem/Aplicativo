package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ConversarDemandaUseCaseTest {
    private val pergunta = MensagemConversa(PapelMensagem.USUARIO, "Lâmpada apagada na rua")

    @Test fun encaminhaSomenteHistoricoFornecidoERetornaPerguntaSemPersistir() = runTest {
        var recebido: List<MensagemConversa>? = null
        val resposta = RespostaAssistente("Em que local ocorreu?")
        val caso = ConversarDemandaUseCase { mensagens -> recebido = mensagens; resposta }
        assertEquals(resposta, caso(listOf(pergunta)))
        assertEquals(listOf(pergunta), recebido)
        assertNull(resposta.rascunho)
    }

    @Test fun rejeitaClassesInvalidasSemChamarServico() = runTest {
        var chamadas = 0
        val caso = ConversarDemandaUseCase { chamadas++; RespostaAssistente("Pergunta") }
        val invalidas = listOf(emptyList(), listOf(pergunta.copy(texto = "")), listOf(pergunta.copy(texto = " \n ")),
            listOf(pergunta.copy(papel = PapelMensagem.ASSISTENTE)), listOf(pergunta.copy(texto = "a".repeat(4001))), List(21) { pergunta })
        invalidas.forEach { entrada ->
            try { caso(entrada); fail("Entrada inválida foi aceita") } catch (_: IllegalArgumentException) { }
        }
        assertEquals(0, chamadas)
    }

    @Test fun aceitaLimitesDeUmCaractere4000CaracteresE20Mensagens() = runTest {
        var chamadas = 0
        val caso = ConversarDemandaUseCase { chamadas++; RespostaAssistente("Pergunta complementar") }
        caso(listOf(pergunta.copy(texto = "a")))
        caso(listOf(pergunta.copy(texto = "a".repeat(4000))))
        caso(List(20) { pergunta })
        assertEquals(3, chamadas)
    }

    @Test fun respostaVaziaOuExcessivaNaoViraMensagemValida() = runTest {
        listOf("", "  ", "a".repeat(4001)).forEach { texto ->
            try { ConversarDemandaUseCase { RespostaAssistente(texto) }(listOf(pergunta)); fail("Resposta inválida") }
            catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun rascunhoSoERevisavelComTituloDescricaoECategoriaSemInventarLocalizacao() {
        val rascunho = RascunhoDemanda("Iluminação", "Lâmpada apagada", Categoria.ILUMINACAO_PUBLICA)
        assertTrue(rascunho.revisavel())
        assertEquals("", rascunho.localizacao)
        assertFalse(rascunho.copy(titulo = " ").revisavel())
        assertFalse(rascunho.copy(descricao = "").revisavel())
        assertFalse(rascunho.copy(categoria = null).revisavel())
    }
}
