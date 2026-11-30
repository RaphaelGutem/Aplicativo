package com.example.ajudacidado.data.repository

import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.data.local.ArmazenamentoConta
import com.example.ajudacidado.domain.repository.DemandaRepository
import kotlinx.coroutines.flow.map

/** Instância por UID; nunca reutiliza a fila ou o cache de outra conta. */
class DemandaContaRepository(val uid: String, val replica: ArmazenamentoConta, private val uidAtual: () -> String?,
    private val agendar: (String) -> Unit) : DemandaRepository {
    private fun conferir() = check(uidAtual() == uid) { "Sessão alterada" }
    private fun agendarAposCommit() {
        try { agendar(uid) }
        catch (cancelamento: kotlinx.coroutines.CancellationException) { throw cancelamento }
        catch (_: Exception) { /* Outbox já persistida; retomar ao abrir ou no periódico. */ }
    }
    val demandas = replica.observar(uid).map { lista ->
        if (uidAtual() != uid) emptyList() else lista
    }
    val pendencias = replica.observarPendencias(uid)
    val legadas = replica.observarLegadas()
    override suspend fun registrar(demanda: Demanda) { conferir(); replica.salvar(uid, demanda); agendarAposCommit() }
    override suspend fun buscarPorId(id: String): Demanda? { conferir(); limparExpiradas(); return replica.buscar(uid, id) }
    override suspend fun listarTodas(): List<Demanda> { conferir(); limparExpiradas(); return replica.listar(uid) }
    override suspend fun cancelar(id: String): Boolean { conferir(); return replica.cancelar(uid, id).also { if (it) agendarAposCommit() } }
    override suspend fun limparExpiradas(): Int { conferir(); return replica.limpar(uid).also { if (it > 0) agendarAposCommit() } }
    suspend fun excluir(id: String): Boolean { conferir(); return replica.excluir(uid, id).also { if (it) agendarAposCommit() } }
    suspend fun migrar(ids: List<String>): Int { conferir(); return replica.migrarLegadas(uid, ids).also { if (it > 0) agendarAposCommit() } }
    suspend fun resolver(id: String, manterLocal: Boolean) { conferir(); replica.resolver(uid, id, manterLocal); agendarAposCommit() }
    fun sincronizar() { conferir(); agendar(uid) }
}
