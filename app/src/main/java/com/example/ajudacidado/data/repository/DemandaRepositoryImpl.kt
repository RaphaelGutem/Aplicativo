package com.example.ajudacidado.data.repository

import com.example.ajudacidado.data.local.dao.DemandaDao
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.usecase.AvaliarRetencaoDemandaUseCase

class DemandaRepositoryImpl(
    private val demandaDao: DemandaDao,
    private val relogio: Relogio
) : DemandaRepository {

    override suspend fun registrar(demanda: Demanda) {
        demandaDao.inserirComRegistroEstado(
            DemandaEntity(
                id = demanda.id,
                titulo = demanda.titulo,
                descricao = demanda.descricao,
                categoria = demanda.categoria.name,
                prioridade = demanda.prioridade.name,
                status = demanda.status.name,
                localizacao = demanda.localizacao,
                dataCriacao = demanda.dataCriacao
            ), relogio.agora()
        )
    }

    override suspend fun buscarPorId(id: String): Demanda? {
        limparExpiradas()
        return demandaDao.buscarPorId(id)?.toDomain()
    }

    override suspend fun listarTodas(): List<Demanda> {
        limparExpiradas()
        return demandaDao.listarTodas().map { it.toDomain() }
    }

    override suspend fun cancelar(id: String): Boolean {
        val agora = relogio.agora()
        return demandaDao.cancelar(
            id, StatusDemanda.CANCELADA.name,
            StatusDemanda.entries.filter { it.podeCancelar() }.map { it.name },
            agora.paredeMillis, agora.decorridoMillis, agora.inicializacao
        ) == 1
    }

    override suspend fun limparExpiradas(): Int {
        val agora = relogio.agora()
        val avaliar = AvaliarRetencaoDemandaUseCase()
        return demandaDao.listarParaLimpeza().sumOf { demanda ->
            val resultado = avaliar(StatusDemanda.valueOf(demanda.status), MarcacaoRetencao(
                demanda.dataAlteracaoStatus, demanda.retencaoAcumuladaMillis,
                demanda.retencaoVerificacaoElapsed, demanda.retencaoVerificacaoBoot
            ), agora)
            val marcacao = resultado.marcacao
            demandaDao.aplicarRetencao(demanda, demanda.copy(
                dataAlteracaoStatus = marcacao.dataEstado,
                retencaoAcumuladaMillis = marcacao.acumuladoMillis,
                retencaoVerificacaoElapsed = marcacao.ultimoDecorridoMillis,
                retencaoVerificacaoBoot = marcacao.inicializacao
            ), resultado.excluir)
        }
    }

    private fun DemandaEntity.toDomain(): Demanda {
        return Demanda(
            id = id,
            titulo = titulo,
            descricao = descricao,
            categoria = Categoria.valueOf(categoria),
            prioridade = Prioridade.valueOf(prioridade),
            status = StatusDemanda.valueOf(status),
            localizacao = localizacao,
            dataCriacao = dataCriacao,
            dataAlteracaoStatus = dataAlteracaoStatus
        )
    }
}
