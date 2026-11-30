package com.example.ajudacidado.ui

import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.repository.CidadaoRepository
import com.example.ajudacidado.domain.usecase.ResultadoCadastroCidadao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class CidadaoViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun preparar() = Dispatchers.setMain(dispatcher)
    @After fun restaurar() = Dispatchers.resetMain()

    private class FakeRepository(val falhar: Boolean = false) : CidadaoRepository {
        val perfil = MutableStateFlow<Cidadao?>(null)
        override fun observarAtual() = perfil
        override suspend fun cadastrar(cidadao: Cidadao): Boolean {
            check(!falhar)
            perfil.value = cidadao
            return true
        }
    }

    @Test
    fun cadastroAtualizaPerfilObservado() = runTest {
        val viewModel = CidadaoViewModel(FakeRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.cidadao.collect {} }
        var resultado: ResultadoCadastroCidadao? = null
        val perfil = Cidadao("Ana", "ana@example.org")
        viewModel.cadastrarCidadao(perfil) { resultado = it }
        runCurrent()
        assertEquals(ResultadoCadastroCidadao.SUCESSO, resultado)
        assertEquals(perfil, viewModel.cidadao.value)
    }

    @Test
    fun falhaDePersistenciaRetornaErroSemSucessoFalso() = runTest {
        val viewModel = CidadaoViewModel(FakeRepository(falhar = true))
        var resultado: ResultadoCadastroCidadao? = null
        viewModel.cadastrarCidadao(Cidadao("Ana", "ana@example.org")) { resultado = it }
        runCurrent()
        assertEquals(ResultadoCadastroCidadao.FALHA, resultado)
        assertNull(viewModel.cidadao.value)
    }
}
