package com.example.ajudacidado.data.remote

import com.example.ajudacidado.domain.model.*
import org.json.JSONObject

/** Mesmo contrato para nuvem e cópia remota de conflito, sem credenciais/checkpoints de dispositivo. */
object DocumentoDemanda {
    fun mapa(v: VersaoRemota): Map<String, Any?> = mapOf(
        "id" to v.id, "ownerUid" to v.uid, "versao" to v.versao, "mutacao" to v.mutacao,
        "atualizadoEm" to v.atualizadoEm, "excluida" to (v.demanda == null),
        "dados" to v.demanda?.let { mapOf(
            "titulo" to it.titulo, "descricao" to it.descricao, "categoria" to it.categoria.name,
            "prioridade" to it.prioridade.name, "status" to it.status.name, "localizacao" to it.localizacao,
            "dataCriacao" to it.dataCriacao, "dataAlteracaoStatus" to it.dataAlteracaoStatus
        ) }
    )
    fun ler(m: Map<String, Any?>): VersaoRemota {
        fun string(key: String) = (m[key] as? String)?.also { require(it.isNotBlank()) } ?: error("Contrato inválido")
        val uid = string("ownerUid"); val id = string("id")
        require('/' !in uid && '/' !in id && id != "." && id != "..")
        val versao = (m["versao"] as? Number)?.toLong() ?: error("Versão ausente")
        require(versao > 0)
        val excluida = m["excluida"] as? Boolean ?: error("Estado ausente")
        val demanda = if (excluida) { require(m["dados"] == null); null } else {
            val d = m["dados"] as? Map<*, *> ?: error("Relato ausente")
            fun texto(key: String) = d[key] as? String ?: error("Campo inválido")
            Demanda(id, texto("titulo").also { require(it.isNotBlank()) },
                texto("descricao").also { require(it.isNotBlank()) }, Categoria.valueOf(texto("categoria")),
                Prioridade.valueOf(texto("prioridade")), StatusDemanda.valueOf(texto("status")),
                d["localizacao"]?.let { it as? String ?: error("Local inválido") },
                (d["dataCriacao"] as? Number)?.toLong() ?: error("Data ausente"),
                (d["dataAlteracaoStatus"] as? Number)?.toLong())
        }
        return VersaoRemota(uid, id, versao, string("mutacao"),
            (m["atualizadoEm"] as? Number)?.toLong() ?: error("Atualização ausente"), demanda)
    }
    fun json(v: VersaoRemota): String = JSONObject(mapa(v)).toString()
    fun deJson(valor: String): VersaoRemota {
        fun converter(value: Any?): Any? = when (value) {
            JSONObject.NULL -> null
            is JSONObject -> value.keys().asSequence().associateWith { converter(value.get(it)) }
            else -> value
        }
        @Suppress("UNCHECKED_CAST")
        return ler(converter(JSONObject(valor)) as Map<String, Any?>)
    }
}
