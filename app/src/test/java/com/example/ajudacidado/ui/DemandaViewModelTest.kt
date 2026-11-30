package com.example.ajudacidado.ui

import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.Prioridade
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.domain.repository.DemandaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DemandaViewModelTest {
    @Test fun cancelamentoDeCoroutinesNaoDisparaCallbacksDeOutraSessao() = runTest {
        var callbacks = 0
        val base = FakeDemandaRepository().apply { demandas += demanda() }
        val repo = object : DemandaRepository by base {
            override suspend fun registrar(demanda: Demanda): Unit = throw kotlinx.coroutines.CancellationException()
            override suspend fun listarTodas(): List<Demanda> = throw kotlinx.coroutines.CancellationException()
            override suspend fun cancelar(id: String): Boolean = throw kotlinx.coroutines.CancellationException()
        }
        val vm = DemandaViewModel(repo)
        vm.registrarDemanda(demanda()) { callbacks++ }
        vm.listarDemandas { callbacks++ }
        vm.cancelarDemanda("id-1") { callbacks++ }
        advanceUntilIdle()
        assertEquals(0, callbacks)
    }

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun configurarDispatcherPrincipal() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun restaurarDispatcherPrincipal() {
        Dispatchers.resetMain()
    }

    private class FakeDemandaRepository : DemandaRepository {
        override suspend fun limparExpiradas() = 0
        val demandas = mutableListOf<Demanda>()
        var falharAoRegistrar = false
        var falharAoListar = false
        var falharAoCancelar = false

        override suspend fun cancelar(id: String): Boolean {
            check(!falharAoCancelar)
            val indice = demandas.indexOfFirst { it.id == id && it.status.podeCancelar() }
            if (indice < 0) return false
            demandas[indice] = demandas[indice].copy(status = StatusDemanda.CANCELADA)
            return true
        }

        override suspend fun registrar(demanda: Demanda) {
            check(!falharAoRegistrar)
            demandas += demanda
        }

        override suspend fun buscarPorId(id: String): Demanda? =
            demandas.firstOrNull { it.id == id }

        override suspend fun listarTodas(): List<Demanda> {
            check(!falharAoListar)
            return demandas.toList()
        }
    }

    private fun demanda(titulo: String = "Buraco") = Demanda(
        id = "id-1",
        titulo = titulo,
        descricao = "Descrição válida",
        categoria = Categoria.INFRAESTRUTURA,
        prioridade = Prioridade.MEDIA,
        status = StatusDemanda.RECEBIDA,
        localizacao = null,
        dataCriacao = 1L
    )

    @Test
    fun registraDemandaValidaERetornaSucesso() = runTest {
        val repository = FakeDemandaRepository()
        val viewModel = DemandaViewModel(repository)
        var resultado: Boolean? = null

        viewModel.registrarDemanda(demanda()) { resultado = it }
        advanceUntilIdle()

        assertTrue(resultado == true)
        assertEquals(1, repository.demandas.size)
    }

    @Test
    fun rejeitaDemandaInvalidaSemPersistir() = runTest {
        val repository = FakeDemandaRepository()
        val viewModel = DemandaViewModel(repository)
        var resultado: Boolean? = null

        viewModel.registrarDemanda(demanda(titulo = "   ")) { resultado = it }
        advanceUntilIdle()

        assertFalse(resultado == true)
        assertTrue(repository.demandas.isEmpty())
    }

    @Test
    fun falhaDoRepositorioNaoPropagaCrash() = runTest {
        val repository = FakeDemandaRepository().apply { falharAoRegistrar = true }
        val viewModel = DemandaViewModel(repository)
        var resultado: Boolean? = null

        viewModel.registrarDemanda(demanda()) { resultado = it }
        advanceUntilIdle()

        assertFalse(resultado == true)
    }

    @Test
    fun falhaAoListarRetornaListaVazia() = runTest {
        val repository = FakeDemandaRepository().apply { falharAoListar = true }
        val viewModel = DemandaViewModel(repository)
        var resultado: List<Demanda>? = null

        viewModel.listarDemandas { resultado = it }
        advanceUntilIdle()

        assertEquals(emptyList<Demanda>(), resultado)
    }

    @Test
    fun factoryCriaViewModelParaClasseConhecidaERejeitaOutraClasse() {
        val factory = DemandaViewModelFactory(FakeDemandaRepository())

        assertNotNull(factory.create(DemandaViewModel::class.java))
        try {
            factory.create(ViewModelSemDemanda::class.java)
            fail("Classes desconhecidas não podem ser criadas pela factory")
        } catch (_: IllegalArgumentException) {
            // Caminho de erro esperado pela ViewModelProvider.Factory.
        }
    }

    private class ViewModelSemDemanda : androidx.lifecycle.ViewModel()

    @Test
    fun cancelaDemandaERetornaResultadoPersistido() = runTest {
        val repository = FakeDemandaRepository().apply { demandas += demanda() }
        val viewModel = DemandaViewModel(repository)
        var resultado: Boolean? = null
        viewModel.cancelarDemanda("id-1") { resultado = it }
        advanceUntilIdle()
        assertEquals(true, resultado)
        assertEquals(StatusDemanda.CANCELADA, repository.demandas.single().status)
    }

    @Test
    fun falhaAoCancelarNaoInformaSucesso() = runTest {
        val repository = FakeDemandaRepository().apply { demandas += demanda(); falharAoCancelar = true }
        var resultado: Boolean? = null
        DemandaViewModel(repository).cancelarDemanda("id-1") { resultado = it }
        advanceUntilIdle()
        assertEquals(false, resultado)
        assertEquals(StatusDemanda.RECEBIDA, repository.demandas.single().status)
    }
}
