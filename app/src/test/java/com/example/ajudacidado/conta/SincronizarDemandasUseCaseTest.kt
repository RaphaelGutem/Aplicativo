package com.example.ajudacidado.conta

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.*
import com.example.ajudacidado.domain.usecase.SincronizarDemandasUseCase
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class SincronizarDemandasUseCaseTest {
    private val mudanca = AlteracaoPendente("A", "id", "mutacao", 0, null)
    private val remoto = VersaoRemota("A", "id", 1, "mutacao", 1, null)
    private class Local(val itens: List<AlteracaoPendente>) : ReplicaLocal {
        var confirmadas = 0; var conflitos = 0; var falhas = 0; var recebidas = 0
        override suspend fun pendentes(uid: String) = itens
        override suspend fun confirmar(alteracao: AlteracaoPendente, remoto: VersaoRemota) { confirmadas++ }
        override suspend fun conflito(alteracao: AlteracaoPendente, remoto: VersaoRemota) { conflitos++ }
        override suspend fun falha(alteracao: AlteracaoPendente) { falhas++ }
        override suspend fun receber(uid: String, remotos: List<VersaoRemota>) { recebidas += remotos.size }
    }
    @Test fun enviaConfirmaERecuperaSemMisturarContas() = runBlocking {
        val local = Local(listOf(mudanca)); var envios = 0
        val nuvem = object : NuvemDemandas {
            override suspend fun enviar(alteracao: AlteracaoPendente): ResultadoEnvio { envios++; assertEquals("A", alteracao.uid); return ResultadoEnvio(remoto, false) }
            override suspend fun listar(uid: String) = listOf(remoto).also { assertEquals("A", uid) }
        }
        assertTrue(SincronizarDemandasUseCase(local, nuvem) { "A" }("A"))
        assertEquals(1, envios); assertEquals(1, local.confirmadas); assertEquals(1, local.recebidas)
    }
    @Test fun filaDeOutraContaNaoDisparaRede() = runBlocking {
        val local = Local(listOf(mudanca))
        val nuvem = object : NuvemDemandas {
            override suspend fun enviar(alteracao: AlteracaoPendente): ResultadoEnvio = error("Não deve chamar")
            override suspend fun listar(uid: String): List<VersaoRemota> = error("Não deve chamar")
        }
        assertTrue(SincronizarDemandasUseCase(local, nuvem) { "B" }("A"))
        assertEquals(0, local.confirmadas)
    }
    @Test fun conflitoERegistradoSemConfirmarAlteracao() = runBlocking {
        val local = Local(listOf(mudanca))
        val nuvem = object : NuvemDemandas {
            override suspend fun enviar(alteracao: AlteracaoPendente) = ResultadoEnvio(remoto.copy(mutacao = "de-outro-dispositivo"), true)
            override suspend fun listar(uid: String) = emptyList<VersaoRemota>()
        }
        assertTrue(SincronizarDemandasUseCase(local, nuvem) { "A" }("A"))
        assertEquals(1, local.conflitos); assertEquals(0, local.confirmadas)
    }
    @Test fun falhaDeRedePreservaPendenciaEPedeRetry() = runBlocking {
        val local = Local(listOf(mudanca))
        val nuvem = object : NuvemDemandas {
            override suspend fun enviar(alteracao: AlteracaoPendente): ResultadoEnvio = error("Offline")
            override suspend fun listar(uid: String): List<VersaoRemota> = error("Offline")
        }
        assertFalse(SincronizarDemandasUseCase(local, nuvem) { "A" }("A"))
        assertEquals(1, local.falhas); assertEquals(0, local.confirmadas)
    }
    @Test fun trocaDeContaDuranteEnvioInterrompeConsultaSeguindoUidOriginal() = runBlocking {
        var uid = "A"; val local = Local(listOf(mudanca))
        val nuvem = object : NuvemDemandas {
            override suspend fun enviar(alteracao: AlteracaoPendente) = ResultadoEnvio(remoto, false).also { uid = "B" }
            override suspend fun listar(uid: String): List<VersaoRemota> = error("Não deve consultar depois da troca")
        }
        assertTrue(SincronizarDemandasUseCase(local, nuvem) { uid }("A")); assertEquals(1, local.confirmadas)
    }
    @Test fun cancelamentoNaoViraFalhaOuRetry() = runBlocking {
        val local = Local(listOf(mudanca)); val nuvem = object : NuvemDemandas {
            override suspend fun enviar(alteracao: AlteracaoPendente): ResultadoEnvio = throw CancellationException()
            override suspend fun listar(uid: String) = emptyList<VersaoRemota>()
        }
        try { SincronizarDemandasUseCase(local, nuvem) { "A" }("A"); fail() } catch (_: CancellationException) { }
        assertEquals(0, local.falhas)
    }
}
