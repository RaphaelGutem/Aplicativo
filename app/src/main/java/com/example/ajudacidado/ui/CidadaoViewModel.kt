package com.example.ajudacidado.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.repository.CidadaoRepository
import com.example.ajudacidado.domain.usecase.CadastrarCidadaoUseCase
import com.example.ajudacidado.domain.usecase.ResultadoCadastroCidadao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CidadaoViewModel(repository: CidadaoRepository) : ViewModel() {
    val cidadao = repository.observarAtual().catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    private val cadastrar = CadastrarCidadaoUseCase(repository)

    fun cadastrarCidadao(cidadao: Cidadao, onResultado: (ResultadoCadastroCidadao) -> Unit) {
        viewModelScope.launch {
            val resultado = try { cadastrar(cidadao) }
            catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { ResultadoCadastroCidadao.FALHA }
            onResultado(resultado)
        }
    }
}

class CidadaoViewModelFactory(private val repository: CidadaoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(CidadaoViewModel::class.java)) { "ViewModel desconhecido: ${modelClass.name}" }
        @Suppress("UNCHECKED_CAST")
        return CidadaoViewModel(repository) as T
    }
}
