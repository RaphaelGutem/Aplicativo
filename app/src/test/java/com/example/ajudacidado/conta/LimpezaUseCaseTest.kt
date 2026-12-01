package com.example.ajudacidado.conta

import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.usecase.LimparDemandasExpiradasUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LimpezaUseCaseTest {
    @Test fun limpezaDelegaAoRepositorioSemCancelarExcluirOuReatribuirRegistros() = runBlocking {
        var chamadas = 0
        val repo = object : DemandaRepository {
            override suspend fun registrar(demanda: Demanda): Unit = error("Não deve registrar")
            override suspend fun buscarPorId(id: String): Demanda? = error("Não deve buscar")
            override suspend fun listarTodas(): List<Demanda> = error("Não deve listar")
            override suspend fun cancelar(id: String): Boolean = error("Não deve cancelar")
            override suspend fun limparExpiradas(): Int { chamadas++; return 2 }
        }
        assertEquals(2, LimparDemandasExpiradasUseCase(repo)())
        assertEquals(1, chamadas)
    }
}
