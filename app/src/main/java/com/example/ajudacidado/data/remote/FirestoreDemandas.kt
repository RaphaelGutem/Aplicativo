package com.example.ajudacidado.data.remote

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.NuvemDemandas
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import kotlinx.coroutines.tasks.await

class FirestoreDemandas(private val db: FirebaseFirestore, private val auth: FirebaseAuth) : NuvemDemandas {
    private fun conferir(uid: String) { check(auth.currentUser?.uid == uid) { "Sessão alterada" } }
    private fun colecao(uid: String) = db.collection("users").document(uid).collection("demands")
    private fun ler(snapshot: DocumentSnapshot): VersaoRemota {
        val mapa = snapshot.data?.toMutableMap() ?: error("Documento ausente")
        mapa["atualizadoEm"] = (mapa["atualizadoEm"] as? Timestamp)?.toDate()?.time ?: error("Data do servidor ausente")
        return DocumentoDemanda.ler(mapa).also { require(it.id == snapshot.id) }
    }
    override suspend fun enviar(alteracao: AlteracaoPendente): ResultadoEnvio {
        conferir(alteracao.uid)
        val ref = colecao(alteracao.uid).document(alteracao.id)
        return db.runTransaction { tx ->
            conferir(alteracao.uid)
            val snapshot = tx.get(ref)
            val anterior = if (snapshot.exists()) ler(snapshot) else null
            require(anterior == null || anterior.uid == alteracao.uid)
            if (anterior?.mutacao == alteracao.mutacao) ResultadoEnvio(anterior, false)
            else if ((anterior?.versao ?: 0) != alteracao.versaoBase ||
                (anterior?.demanda == null && anterior != null && alteracao.demanda != null)) {
                ResultadoEnvio(anterior ?: error("Documento remoto removido fora do protocolo"), true)
            } else {
                val novo = VersaoRemota(alteracao.uid, alteracao.id, Math.addExact(alteracao.versaoBase, 1),
                    alteracao.mutacao, System.currentTimeMillis(), alteracao.demanda)
                val dados = DocumentoDemanda.mapa(novo).toMutableMap()
                dados["atualizadoEm"] = FieldValue.serverTimestamp()
                tx.set(ref, dados)
                ResultadoEnvio(novo, false)
            }
        }.await()
    }
    override suspend fun listar(uid: String): List<VersaoRemota> {
        conferir(uid)
        return colecao(uid).get(Source.SERVER).await().documents.map { ler(it).also { v -> require(v.uid == uid) } }
    }
}
