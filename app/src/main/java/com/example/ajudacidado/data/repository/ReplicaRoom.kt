package com.example.ajudacidado.data.repository

import androidx.room.withTransaction
import kotlinx.coroutines.flow.map
import com.example.ajudacidado.data.local.ArmazenamentoConta
import com.example.ajudacidado.data.local.AppDatabase
import com.example.ajudacidado.data.local.entity.*
import com.example.ajudacidado.data.remote.DocumentoDemanda
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.ReplicaLocal
import com.example.ajudacidado.domain.usecase.AvaliarRetencaoDemandaUseCase
import java.util.UUID

class ReplicaRoom(private val db: AppDatabase, private val relogio: Relogio) : ReplicaLocal, ArmazenamentoConta {
    val dao = db.contaDemandaDao()
    override fun observar(uid: String) = dao.observar(uid).map { lista -> lista.map { it.registro.dominio() } }
    override fun observarPendencias(uid: String) = dao.observarPendencias(uid)
    override fun observarLegadas() = dao.observarLegadas()
    override suspend fun listar(uid: String) = dao.listar(uid).map { it.registro.dominio() }
    override suspend fun buscar(uid: String, id: String) = dao.buscar(uid, id)?.registro?.dominio()
    fun DemandaEntity.dominio() = Demanda(id, titulo, descricao, Categoria.valueOf(categoria),
        Prioridade.valueOf(prioridade), StatusDemanda.valueOf(status), localizacao, dataCriacao, dataAlteracaoStatus)
    private fun Demanda.entidade() = DemandaEntity(id, titulo, descricao, categoria.name, prioridade.name,
        status.name, localizacao, dataCriacao, dataAlteracaoStatus)
    private fun preparar(d: Demanda, anterior: DemandaEntity?): DemandaEntity {
        val agora = relogio.agora()
        val igual = anterior?.status == d.status.name
        return d.entidade().copy(dataAlteracaoStatus = if (igual) anterior?.dataAlteracaoStatus else agora.paredeMillis,
            retencaoAcumuladaMillis = if (igual) anterior?.retencaoAcumuladaMillis ?: 0 else 0,
            retencaoVerificacaoElapsed = if (igual) anterior?.retencaoVerificacaoElapsed else agora.decorridoMillis,
            retencaoVerificacaoBoot = if (igual) anterior?.retencaoVerificacaoBoot else agora.inicializacao)
    }
    override suspend fun salvar(uid: String, demanda: Demanda) = db.withTransaction {
        require(uid.isNotBlank() && demanda.id.isNotBlank() && '/' !in demanda.id)
        check(dao.pendencia(uid, demanda.id)?.conflitoJson == null) { "Resolva o conflito antes de alterar" }
        val antiga = dao.buscar(uid, demanda.id)
        require(antiga == null || antiga.registro.dataCriacao == demanda.dataCriacao)
        dao.salvar(DemandaContaEntity(uid, preparar(demanda, antiga?.registro), antiga?.versaoRemota ?: 0, relogio.agora().paredeMillis))
        dao.salvarPendencia(PendenciaSyncEntity(uid, demanda.id, UUID.randomUUID().toString(), antiga?.versaoRemota ?: 0))
    }
    override suspend fun cancelar(uid: String, id: String): Boolean = db.withTransaction {
        val atual = dao.buscar(uid, id) ?: return@withTransaction false
        if (!StatusDemanda.valueOf(atual.registro.status).podeCancelar()) return@withTransaction false
        salvar(uid, atual.registro.dominio().copy(status = StatusDemanda.CANCELADA))
        true
    }
    override suspend fun excluir(uid: String, id: String): Boolean = excluirInterno(uid, id, false)
    private suspend fun excluirInterno(uid: String, id: String, retencao: Boolean): Boolean = db.withTransaction {
        val atual = dao.buscar(uid, id) ?: return@withTransaction false
        val pendente = dao.pendencia(uid, id)
        check(retencao || pendente?.conflitoJson == null) { "Resolva o conflito antes de excluir" }
        dao.salvarPendencia(PendenciaSyncEntity(uid, id, UUID.randomUUID().toString(), atual.versaoRemota,
            excluir = true, conflitoJson = pendente?.conflitoJson))
        dao.excluir(uid, id)
        true
    }
    override suspend fun migrarLegadas(uid: String, ids: List<String>): Int = db.withTransaction {
        var total = 0
        for (id in ids.distinct()) {
            val antiga = db.demandaDao().buscarPorId(id) ?: continue
            require(com.example.ajudacidado.domain.usecase.ValidarDemandaUseCase()(antiga.dominio())) { "Relato legado precisa de revisão" }
            check(dao.buscar(uid, id) == null && dao.pendencia(uid, id) == null) { "ID já existente na conta; migração preservada" }
            dao.salvar(DemandaContaEntity(uid, antiga, 0, relogio.agora().paredeMillis))
            dao.salvarPendencia(PendenciaSyncEntity(uid, id, UUID.randomUUID().toString(), 0))
            db.demandaDao().excluirPorId(id)
            total++
        }
        total
    }
    override suspend fun limpar(uid: String): Int = db.withTransaction {
        val agora = relogio.agora()
        var total = 0
        for (conta in dao.listar(uid)) {
            val d = conta.registro
            val avaliacao = AvaliarRetencaoDemandaUseCase()(StatusDemanda.valueOf(d.status),
                MarcacaoRetencao(d.dataAlteracaoStatus, d.retencaoAcumuladaMillis, d.retencaoVerificacaoElapsed, d.retencaoVerificacaoBoot), agora)
            if (avaliacao.excluir) { if (excluirInterno(uid, d.id, true)) total++ }
            else {
                val m = avaliacao.marcacao
                val atual = d.copy(dataAlteracaoStatus = m.dataEstado, retencaoAcumuladaMillis = m.acumuladoMillis,
                    retencaoVerificacaoElapsed = m.ultimoDecorridoMillis, retencaoVerificacaoBoot = m.inicializacao)
                if (atual != d) dao.salvar(conta.copy(registro = atual))
            }
        }
        total
    }
    suspend fun limparTodas(): Int = dao.proprietarios().sumOf { limpar(it) }
    override suspend fun pendentes(uid: String): List<AlteracaoPendente> = db.withTransaction {
        dao.pendencias(uid).filter { it.conflitoJson == null }.map { p ->
            AlteracaoPendente(uid, p.id, p.mutacao, p.versaoBase,
                if (p.excluir) null else requireNotNull(dao.buscar(uid, p.id)).registro.dominio())
        }
    }
    override suspend fun confirmar(alteracao: AlteracaoPendente, remoto: VersaoRemota) = db.withTransaction {
        require(remoto.uid == alteracao.uid && remoto.id == alteracao.id)
        val atual = dao.pendencia(alteracao.uid, alteracao.id) ?: return@withTransaction
        if (atual.mutacao == alteracao.mutacao) dao.removerPendencia(atual.ownerUid, atual.id)
        else if (atual.versaoBase == alteracao.versaoBase && atual.conflitoJson == null)
            dao.salvarPendencia(atual.copy(versaoBase = remoto.versao))
        dao.buscar(atual.ownerUid, atual.id)?.let { dao.salvar(it.copy(versaoRemota = maxOf(it.versaoRemota, remoto.versao))) }
        Unit
    }
    override suspend fun conflito(alteracao: AlteracaoPendente, remoto: VersaoRemota) = db.withTransaction {
        val p = dao.pendencia(alteracao.uid, alteracao.id) ?: return@withTransaction
        if (p.versaoBase <= alteracao.versaoBase)
            dao.salvarPendencia(p.copy(conflitoJson = DocumentoDemanda.json(remoto), falha = false))
    }
    override suspend fun falha(alteracao: AlteracaoPendente) = db.withTransaction {
        val p = dao.pendencia(alteracao.uid, alteracao.id) ?: return@withTransaction
        if (p.mutacao == alteracao.mutacao) dao.salvarPendencia(p.copy(falha = true))
    }
    private suspend fun aplicar(remoto: VersaoRemota) {
        if (remoto.demanda == null) dao.excluir(remoto.uid, remoto.id)
        else {
            val antigo = dao.buscar(remoto.uid, remoto.id)
            val dados = remoto.demanda.entidade()
            val agora = relogio.agora()
            val mesmoEstado = antigo?.registro?.let { it.status == dados.status && it.dataAlteracaoStatus == dados.dataAlteracaoStatus } == true
            val local = dados.copy(retencaoAcumuladaMillis = if (mesmoEstado) antigo!!.registro.retencaoAcumuladaMillis else 0,
                retencaoVerificacaoElapsed = if (mesmoEstado) antigo!!.registro.retencaoVerificacaoElapsed else agora.decorridoMillis,
                retencaoVerificacaoBoot = if (mesmoEstado) antigo!!.registro.retencaoVerificacaoBoot else agora.inicializacao)
            dao.salvar(DemandaContaEntity(remoto.uid, local, remoto.versao, remoto.atualizadoEm))
        }
    }
    override suspend fun receber(uid: String, remotos: List<VersaoRemota>) = db.withTransaction {
        require(remotos.all { it.uid == uid })
        for (remoto in remotos) {
            val pendente = dao.pendencia(uid, remoto.id)
            if (pendente != null) {
                if (pendente.mutacao == remoto.mutacao) confirmar(AlteracaoPendente(uid, pendente.id, pendente.mutacao, pendente.versaoBase, null), remoto)
                else if (remoto.versao > pendente.versaoBase) dao.salvarPendencia(pendente.copy(conflitoJson = DocumentoDemanda.json(remoto), falha = false))
            } else {
                val atual = dao.buscar(uid, remoto.id)
                if (atual == null || remoto.versao > atual.versaoRemota) aplicar(remoto)
            }
        }
        // Ausência no resultado nunca é interpretada como exclusão.
    }
    override suspend fun resolver(uid: String, id: String, manterLocal: Boolean) = db.withTransaction {
        val p = dao.pendencia(uid, id) ?: return@withTransaction
        val remoto = DocumentoDemanda.deJson(p.conflitoJson ?: return@withTransaction)
        require(remoto.uid == uid && remoto.id == id)
        if (!manterLocal) { aplicar(remoto); dao.removerPendencia(uid, id) }
        else if (!p.excluir && (remoto.demanda == null || (
            !remoto.demanda.status.podeCancelar() && dao.buscar(uid, id)?.registro?.status != remoto.demanda.status.name))) {
            val local = requireNotNull(dao.buscar(uid, id))
            val novoId = UUID.randomUUID().toString()
            aplicar(remoto); dao.removerPendencia(uid, id)
            salvar(uid, local.registro.dominio().copy(id = novoId))
        } else {
            dao.salvarPendencia(p.copy(mutacao = UUID.randomUUID().toString(), versaoBase = remoto.versao, conflitoJson = null, falha = false))
            dao.buscar(uid, id)?.let { dao.salvar(it.copy(versaoRemota = remoto.versao)) }
        }
    }
}
