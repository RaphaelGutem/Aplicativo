package com.example.ajudacidado

import com.example.ajudacidado.data.remote.AssistenteHttp
import com.example.ajudacidado.domain.model.*
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/** Testes de contrato com transporte controlado; não representam um provedor de IA conectado. */
class AssistenteHttpInstrumentedTest {
    @Test fun rejeitaHttpECredenciaisNaUrl() {
        listOf("http://example.org/chat", "https://user:pass@example.org/chat", "https://example.org/chat?token=x", "https://example.org/chat#x").forEach { url ->
            try { AssistenteHttp(url); fail("URL insegura aceita") } catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun serializaSomenteMensagensERetornaRascunhoSemLocalInventado() = runBlocking {
        var corpo: JSONObject? = null
        val client = AssistenteHttp("https://example.invalid/chat") { url, json ->
            assertEquals("https://example.invalid/chat", url)
            corpo = JSONObject(json)
            """{"mensagem":"Revise os dados","rascunho":{"titulo":"Buraco","descricao":"Buraco na via","categoria":"INFRAESTRUTURA","localizacao":null}}"""
        }
        val resposta = client.responder(listOf(MensagemConversa(PapelMensagem.USUARIO, "Buraco na via")))
        assertEquals(setOf("mensagens"), corpo!!.keys().asSequence().toSet())
        assertEquals("USUARIO", corpo!!.getJSONArray("mensagens").getJSONObject(0).getString("papel"))
        assertEquals("Buraco na via", corpo!!.getJSONArray("mensagens").getJSONObject(0).getString("texto"))
        assertEquals(RascunhoDemanda("Buraco", "Buraco na via", Categoria.INFRAESTRUTURA), resposta.rascunho)
    }

    @Test fun perguntaSemRascunhoPreservaAusenciaDeDados() = runBlocking {
        val client = AssistenteHttp("https://example.invalid/chat") { _, _ -> """{"mensagem":"Pode detalhar o problema?"}""" }
        assertNull(client.responder(listOf(MensagemConversa(PapelMensagem.USUARIO, "Ajuda"))).rascunho)
    }

    @Test fun naoConverteJsonMalformadoOuCategoriaDesconhecidaEmDemanda() = runBlocking {
        listOf("html", """{"mensagem":12}""", """{"mensagem":"x","rascunho":[]}""",
            """{"mensagem":"x","rascunho":{"categoria":"ESTADO_INVENTADO"}}""").forEach { json ->
            val client = AssistenteHttp("https://example.invalid/chat") { _, _ -> json }
            var rejeitou = false
            try { client.responder(listOf(MensagemConversa(PapelMensagem.USUARIO, "Teste"))) }
            catch (_: Exception) { rejeitou = true }
            assertTrue("Resposta inválida foi aceita: $json", rejeitou)
        }
    }
}
