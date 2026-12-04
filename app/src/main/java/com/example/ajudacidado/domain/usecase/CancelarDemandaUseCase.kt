package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.repository.DemandaRepository

class CancelarDemandaUseCase(private val repository: DemandaRepository) {
    suspend operator fun invoke(id: String): Boolean {
        if (id.isBlank()) return false
        val demanda = repository.buscarPorId(id) ?: return false
        if (!demanda.status.podeCancelar()) return false
        // O Repository verifica o estado novamente no UPDATE, evitando uma corrida.
        return repository.cancelar(id)
    }
}
