package com.example.ajudacidado.ui

import com.example.ajudacidado.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class NovaDemandaViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun iniciar() = Dispatchers.setMain(dispatcher)
    @After fun terminar() = Dispatchers.resetMain()

    @Test fun semBackendNaoIniciaConversaNemFingeResposta() = runTest {
        val vm = NovaDemandaViewModel(null)
        vm.atualizarEntrada("Buraco na rua")
        vm.enviar()
        runCurrent()
        assertFalse(vm.disponivel)
        assertTrue(vm.estado.value.mensagens.isEmpty())
        assertNull(vm.estado.value.rascunho)
        assertEquals("Buraco na rua", vm.estado.value.entrada)
    }

    @Test fun enviandoBloqueiaDuplicidadeEPreservaOrdemDoHistorico() = runTest {
        val resposta = CompletableDeferred<RespostaAssistente>()
        var chamadas = 0
        val vm = NovaDemandaViewModel { chamadas++; resposta.await() }
        vm.atualizarEntrada("  Buraco na rua  ")
        vm.enviar(); vm.enviar(); vm.atualizarEntrada("Não deve substituir durante envio")
        runCurrent()
        assertTrue(vm.estado.value.enviando)
        assertEquals(1, chamadas)
        resposta.complete(RespostaAssistente("Em qual rua?"))
        runCurrent()
        assertEquals(listOf(MensagemConversa(PapelMensagem.USUARIO, "Buraco na rua"), MensagemConversa(PapelMensagem.ASSISTENTE, "Em qual rua?")), vm.estado.value.mensagens)
        assertFalse(vm.estado.value.enviando)
        assertEquals("", vm.estado.value.entrada)
    }

    @Test fun falhaPreservaTextoENaoAcrescentaRespostaFicticia() = runTest {
        val vm = NovaDemandaViewModel { throw IllegalStateException("Serviço indisponível") }
        vm.atualizarEntrada("Minha descrição")
        vm.enviar(); runCurrent()
        assertEquals("Minha descrição", vm.estado.value.entrada)
        assertNotNull(vm.estado.value.erro)
        assertTrue(vm.estado.value.mensagens.isEmpty())
        assertFalse(vm.estado.value.enviando)
    }

    @Test fun limparCancelaRespostaAntigaENaoReapareceRascunho() = runTest {
        val resposta = CompletableDeferred<RespostaAssistente>()
        val vm = NovaDemandaViewModel { resposta.await() }
        vm.atualizarEntrada("Relato")
        vm.enviar(); runCurrent()
        vm.limpar()
        resposta.complete(RespostaAssistente("Retorno antigo", RascunhoDemanda("T", "D", Categoria.OUTROS)))
        runCurrent()
        assertEquals(EstadoConversa(), vm.estado.value)
    }

    @Test fun limitesImpedemTrafegoIndevidoSemLimitarFormularioManual() = runTest {
        var chamadas = 0
        val vm = NovaDemandaViewModel { chamadas++; RespostaAssistente("Complemento?") }
        vm.atualizarEntrada(" "); vm.enviar(); runCurrent()
        assertEquals(0, chamadas)
        vm.atualizarEntrada("a".repeat(4001)); vm.enviar(); runCurrent()
        assertNotNull(vm.estado.value.erro)
        repeat(10) { vm.atualizarEntrada("Relato $it"); vm.enviar(); runCurrent() }
        assertEquals(20, vm.estado.value.mensagens.size)
        vm.atualizarEntrada("Outra mensagem"); vm.enviar(); runCurrent()
        assertEquals(10, chamadas)
        assertNotNull(vm.estado.value.erro)
    }
}
