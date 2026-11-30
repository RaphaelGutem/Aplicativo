package com.example.ajudacidado.data.remote

import com.example.ajudacidado.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection

fun interface TransporteAssistente {
    suspend fun postar(endpoint: String, corpo: String): String
}

class TransporteHttpsAssistente : TransporteAssistente {
    override suspend fun postar(endpoint: String, corpo: String): String = withContext(Dispatchers.IO) {
        val connection = URI(endpoint).toURL().openConnection() as HttpsURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "application/json")
            connection.outputStream.use { it.write(corpo.toByteArray(Charsets.UTF_8)) }
            if (connection.responseCode !in 200..299) throw IOException("Serviço de coleta indisponível")
            val output = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(4096)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val length = input.read(buffer)
                    if (length < 0) break
                    if (output.size() + length > MAX_RESPOSTA_BYTES) throw IOException("Resposta acima do limite")
                    output.write(buffer, 0, length)
                }
            }
            output.toString("UTF-8")
        } finally { connection.disconnect() }
    }
    companion object { const val MAX_RESPOSTA_BYTES = 65_536 }
}

/** URL pública de um proxy próprio; nenhuma chave de provedor é aceita ou embutida. */
class AssistenteHttp(
    private val endpoint: String,
    private val transporte: TransporteAssistente = TransporteHttpsAssistente()
) : AssistenteDemanda {
    init {
        val uri = URI(endpoint)
        require(uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null) {
            "Configure um endpoint HTTPS sem credenciais ou tokens na URL"
        }
    }
    override suspend fun responder(historico: List<MensagemConversa>): RespostaAssistente {
        val mensagens = JSONArray()
        historico.forEach { mensagens.put(JSONObject().put("papel", it.papel.name).put("texto", it.texto)) }
        val json = JSONObject(transporte.postar(endpoint, JSONObject().put("mensagens", mensagens).toString()))
        require(json.isNull("rascunho") || json.opt("rascunho") is JSONObject)
        val rascunho = json.optJSONObject("rascunho")?.let { obj ->
            fun texto(campo: String): String = if (obj.isNull(campo)) "" else obj.opt(campo) as? String ?: error("Campo textual inválido")
            RascunhoDemanda(texto("titulo"), texto("descricao"),
                if (obj.isNull("categoria")) null else Categoria.valueOf(obj.getString("categoria")), texto("localizacao"))
        }
        return RespostaAssistente(json.opt("mensagem") as? String ?: error("Mensagem inválida"), rascunho)
    }
}
