package com.example.ajudacidado.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.repository.DemandaRepository
import com.example.ajudacidado.domain.usecase.RegistrarDemandaUseCase
import com.example.ajudacidado.domain.usecase.ValidarDemandaUseCase
import com.example.ajudacidado.domain.usecase.CancelarDemandaUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class DemandaViewModel(
    private val repository: DemandaRepository
) : ViewModel() {

    private val registrarDemandaUseCase =
        RegistrarDemandaUseCase(
            repository,
            ValidarDemandaUseCase()
        )

    fun registrarDemanda(
        demanda: Demanda,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val resultado = try {
                registrarDemandaUseCase(demanda)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                false
            }
            onResultado(resultado)
        }
    }

    fun listarDemandas(
        onResultado: (List<Demanda>) -> Unit
    ) {
        viewModelScope.launch {
            val demandas = try {
                repository.listarTodas()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                emptyList()
            }
            onResultado(demandas)
        }
    }

    fun cancelarDemanda(id: String, onResultado: (Boolean) -> Unit) {
        viewModelScope.launch {
            val resultado = try { CancelarDemandaUseCase(repository)(id) }
            catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { false }
            onResultado(resultado)
        }
    }
}
