package com.example.ajudacidado.data.repository

import com.example.ajudacidado.data.local.dao.CidadaoDao
import com.example.ajudacidado.data.local.entity.CidadaoEntity
import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.repository.CidadaoRepository
import kotlinx.coroutines.flow.map

class CidadaoRepositoryImpl(private val dao: CidadaoDao) : CidadaoRepository {
    override fun observarAtual() = dao.observarAtual().map { it?.let { perfil -> Cidadao(perfil.nome, perfil.email) } }
    override suspend fun cadastrar(cidadao: Cidadao) =
        dao.inserir(CidadaoEntity(nome = cidadao.nome, email = cidadao.email)) != -1L
}
