package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class AvaliarRetencaoDemandaUseCaseTest {
    private val avaliar = AvaliarRetencaoDemandaUseCase()
    private val prazo = AvaliarRetencaoDemandaUseCase.PRAZO_MILLIS
    private val inicio = Instante(1_800_000_000_000L, 1_000L, 7)
    private val marcacao = MarcacaoRetencao(inicio.paredeMillis, 0, inicio.decorridoMillis, inicio.inicializacao)
    private fun apos(millis: Long) = inicio.copy(paredeMillis = inicio.paredeMillis + millis, decorridoMillis = inicio.decorridoMillis + millis)

    @Test fun canceladaMenosDe24HorasNaoExpira() {
        assertFalse(avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo - 1)).excluir)
    }

    @Test fun canceladaExpiraNoLimiteDe24HorasEDepois() {
        assertTrue(avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo)).excluir)
        assertTrue(avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo + 1)).excluir)
    }

    @Test fun recusadaMenosDe24HorasNaoExpira() {
        assertFalse(avaliar(StatusDemanda.RECUSADA, marcacao, apos(prazo - 1)).excluir)
    }

    @Test fun recusadaExpiraNoLimiteDe24HorasEDepois() {
        assertTrue(avaliar(StatusDemanda.RECUSADA, marcacao, apos(prazo)).excluir)
        assertTrue(avaliar(StatusDemanda.RECUSADA, marcacao, apos(prazo + 1)).excluir)
    }

    @Test fun outrosEstadosNuncaExpiram() {
        StatusDemanda.entries.filter { it != StatusDemanda.CANCELADA && it != StatusDemanda.RECUSADA }.forEach {
            assertFalse(it.name, avaliar(it, marcacao, apos(prazo * 10)).excluir)
        }
    }

    @Test fun adiantarRelogioNaoAntecipaERecuarRelogioPostergaExclusao() {
        assertFalse(avaliar(StatusDemanda.CANCELADA, marcacao, apos(1).copy(paredeMillis = Long.MAX_VALUE)).excluir)
        assertFalse(avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo).copy(paredeMillis = inicio.paredeMillis - 1)).excluir)
        assertFalse(avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo).copy(paredeMillis = Long.MIN_VALUE)).excluir)
    }

    @Test fun repetirCheckpointNaoContaMesmoTempoDuasVezes() {
        val primeira = avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo / 2))
        val repetida = avaliar(StatusDemanda.CANCELADA, primeira.marcacao, apos(prazo / 2))
        assertEquals(primeira, repetida)
        assertFalse(repetida.excluir)
        assertTrue(avaliar(StatusDemanda.CANCELADA, repetida.marcacao, apos(prazo)).excluir)
    }

    @Test fun rebootPreservaProgressoSemConfiarEmSaltoDoRelogioOuTempoDesligado() {
        val primeira = avaliar(StatusDemanda.RECUSADA, marcacao, apos(prazo / 2))
        val reinicio = Instante(inicio.paredeMillis + prazo * 100, 1_000, 8)
        val segunda = avaliar(StatusDemanda.RECUSADA, primeira.marcacao, reinicio)
        assertFalse(segunda.excluir)
        assertEquals(prazo / 2 + 1_000, segunda.marcacao.acumuladoMillis)
        assertTrue(avaliar(StatusDemanda.RECUSADA, segunda.marcacao, reinicio.copy(decorridoMillis = prazo / 2)).excluir)
    }

    @Test fun semDataOuSemBootConfiavelNaoApagaPrematuramente() {
        val legado = avaliar(StatusDemanda.CANCELADA, MarcacaoRetencao(), apos(prazo))
        assertFalse(legado.excluir)
        assertEquals(apos(prazo).paredeMillis, legado.marcacao.dataEstado)
        assertEquals(0L, legado.marcacao.acumuladoMillis)
        assertFalse(avaliar(StatusDemanda.CANCELADA, marcacao, apos(prazo).copy(inicializacao = null)).excluir)
        assertFalse(avaliar(StatusDemanda.CANCELADA, marcacao.copy(dataEstado = -1), apos(prazo)).excluir)
    }

    @Test fun regressaoDeMonotonicoNaoRecuaCheckpointNemGeraOverflow() {
        val regressao = avaliar(StatusDemanda.CANCELADA, marcacao, inicio.copy(decorridoMillis = -1))
        assertEquals(marcacao, regressao.marcacao)
        assertFalse(regressao.excluir)
        val extremo = avaliar(StatusDemanda.CANCELADA, marcacao, Instante(Long.MAX_VALUE, Long.MAX_VALUE, 7))
        assertTrue(extremo.excluir)
        assertEquals(prazo, extremo.marcacao.acumuladoMillis)
    }
}
