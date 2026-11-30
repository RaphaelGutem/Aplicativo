package com.example.ajudacidado.domain.repository

import com.example.ajudacidado.domain.model.Cidadao
import kotlinx.coroutines.flow.Flow

interface CidadaoRepository {
    fun observarAtual(): Flow<Cidadao?>
    /** false se já existe um perfil, sem sobrescrevê-lo. */
    suspend fun cadastrar(cidadao: Cidadao): Boolean
}
