package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.model.Instante
import com.example.ajudacidado.domain.model.MarcacaoRetencao
import com.example.ajudacidado.domain.model.StatusDemanda

class AvaliarRetencaoDemandaUseCase {
    data class Resultado(val marcacao: MarcacaoRetencao, val excluir: Boolean)

    operator fun invoke(status: StatusDemanda, anterior: MarcacaoRetencao, agora: Instante): Resultado {
        if (status != StatusDemanda.CANCELADA && status != StatusDemanda.RECUSADA) {
            return Resultado(anterior, false)
        }
        // Legados sem data conhecida recebem uma janela completa, nunca a data de criação.
        if (anterior.dataEstado == null || anterior.dataEstado <= 0) {
            return Resultado(MarcacaoRetencao(agora.paredeMillis, 0, agora.decorridoMillis, agora.inicializacao), false)
        }
        val ultimo = anterior.ultimoDecorridoMillis
        val boot = agora.inicializacao
        if (boot != null && boot == anterior.inicializacao && ultimo != null && agora.decorridoMillis < ultimo) {
            return Resultado(anterior, false)
        }
        val incremento = when {
            boot == null || boot < 0 || agora.decorridoMillis < 0 -> 0L
            anterior.inicializacao == boot && ultimo != null && ultimo >= 0 && agora.decorridoMillis >= ultimo -> agora.decorridoMillis - ultimo
            anterior.inicializacao != null && boot > anterior.inicializacao -> agora.decorridoMillis
            else -> 0L
        }
        // Após reboot, só contamos tempo verificável: o trecho anterior sem checkpoint
        // e o tempo desligado são ignorados, preferindo atraso a exclusão prematura.
        val acumulado = anterior.acumuladoMillis.coerceIn(0, PRAZO_MILLIS)
        val total = acumulado + incremento.coerceIn(0, PRAZO_MILLIS - acumulado)
        val atual = anterior.copy(acumuladoMillis = total, ultimoDecorridoMillis = agora.decorridoMillis, inicializacao = boot)
        val paredeVenceu = agora.paredeMillis >= PRAZO_MILLIS && anterior.dataEstado <= agora.paredeMillis - PRAZO_MILLIS
        return Resultado(atual, total >= PRAZO_MILLIS && paredeVenceu)
    }

    companion object {
        const val PRAZO_MILLIS = 24L * 60 * 60 * 1_000
    }
}
