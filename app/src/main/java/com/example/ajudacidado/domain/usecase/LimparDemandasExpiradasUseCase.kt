package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.repository.DemandaRepository

class LimparDemandasExpiradasUseCase(private val repository: DemandaRepository) {
    suspend operator fun invoke(): Int = repository.limparExpiradas()
}
