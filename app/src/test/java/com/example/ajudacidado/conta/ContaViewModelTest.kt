package com.example.ajudacidado.conta

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.ui.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ContaViewModelTest {
    @Test fun factoryCriaViewModelComSessaoExistenteERejeitaTipoIncorreto() {
        val auth = AuthFake().also { it.usuario.value = UsuarioConta("A","Ana","ana@example.org") }
        val factory = ContaViewModelFactory(auth)
        assertEquals("A", factory.create(ContaViewModel::class.java).usuario.value!!.uid)
        try { factory.create(NovaDemandaViewModel::class.java); fail() } catch (_: IllegalArgumentException) { }
    }
    @Test fun errosDeContaNaoCriamSessaoEExibemAcaoAdequadaAoUsuario() = runTest {
        for ((codigo, trecho) in listOf(ErroConta.EMAIL_EM_USO to "e-mail já cadastrado",
            ErroConta.CREDENCIAIS to "E-mail ou senha inválidos", ErroConta.SENHA to "política do projeto",
            ErroConta.LIMITE to "Aguarde", ErroConta.SESSAO to "Entre novamente",
            ErroConta.EMAIL to "e-mail válido", ErroConta.CAMPOS to "campos obrigatórios")) {
            val auth = AuthFake().also { it.erro = codigo }; val vm = ContaViewModel(auth)
            vm.cadastrar("Ana","ana@example.org","123456","123456"); runCurrent()
            assertNull(vm.usuario.value); assertTrue(vm.operacao.value.erro)
            assertTrue(vm.operacao.value.mensagem!!, vm.operacao.value.mensagem!!.contains(trecho))
            assertFalse(vm.operacao.value.ocupado)
        }
    }
    @Test fun perfilPendenteMantemContaCriadaEPermiteCompletarNome() = runTest {
        val auth = AuthFake().also {
            it.usuario.value = UsuarioConta("A","","ana@example.org")
            it.erro = ErroConta.PERFIL_PENDENTE
        }
        val vm = ContaViewModel(auth); vm.atualizarNome("Ana"); runCurrent()
        assertEquals("A", vm.usuario.value!!.uid); assertTrue(vm.operacao.value.mensagem!!.contains("Complete seu nome"))
        auth.erro = null; vm.atualizarNome("Ana"); runCurrent()
        assertEquals("Ana", vm.usuario.value!!.nome)
    }
    private val dispatcher = StandardTestDispatcher()
    @Before fun iniciar() = Dispatchers.setMain(dispatcher)
    @After fun terminar() = Dispatchers.resetMain()
    @Test fun aguardaCadastroImpedeDuplicidadeEAbreSessaoRealDoContrato() = runTest {
        val espera = CompletableDeferred<Unit>()
        val auth = AuthFake().also { it.esperar = { espera.await() } }; val vm = ContaViewModel(auth)
        vm.cadastrar("Ana", "ana@example.org", "123456", "123456")
        vm.cadastrar("Ana", "ana@example.org", "123456", "123456")
        runCurrent(); assertTrue(vm.operacao.value.ocupado); assertEquals(1, auth.chamadas)
        espera.complete(Unit); runCurrent()
        assertEquals("A", vm.usuario.value!!.uid); assertFalse(vm.operacao.value.ocupado)
    }
    @Test fun loginFalhaMostraErroELiberaRetry() = runTest {
        val auth = AuthFake().also { it.erro = ErroConta.CONEXAO }; val vm = ContaViewModel(auth)
        vm.entrar("ana@example.org", "123456"); runCurrent()
        assertTrue(vm.operacao.value.erro); assertNull(vm.usuario.value); assertFalse(vm.operacao.value.ocupado)
        auth.erro = null; vm.entrar("ana@example.org", "123456"); runCurrent()
        assertNotNull(vm.usuario.value); assertFalse(vm.operacao.value.erro)
    }
    @Test fun redefinicaoUsaMensagemGenericaSemAfirmarExistenciaOuEntrega() = runTest {
        val vm = ContaViewModel(AuthFake()); vm.redefinir("ana@example.org"); runCurrent()
        assertTrue(vm.operacao.value.mensagem!!.startsWith("Se houver uma conta"))
        assertFalse(vm.operacao.value.erro)
    }
    @Test fun perfilAtualizaESairLimpaSessaoEMensagens() = runTest {
        val vm = ContaViewModel(AuthFake())
        vm.entrar("ana@example.org", "123456"); runCurrent(); vm.atualizarNome("Ana Silva"); runCurrent()
        assertEquals("Ana Silva", vm.usuario.value!!.nome)
        vm.sair(); assertNull(vm.usuario.value); assertEquals(EstadoOperacaoConta(), vm.operacao.value)
    }
    @Test fun erroDeConfiguracaoEGenericoSaoVisiveisELimparNaoMudaUsuario() = runTest {
        val auth = AuthFake().also { it.erro = ErroConta.CONFIGURACAO }; val vm = ContaViewModel(auth)
        vm.entrar("ana@example.org", "123456"); runCurrent()
        assertTrue(vm.operacao.value.mensagem!!.contains("não configurado"))
        vm.limparMensagem(); assertNull(vm.operacao.value.mensagem)
        auth.erro = ErroConta.SERVICO; vm.atualizarNome("Ana"); runCurrent(); assertTrue(vm.operacao.value.erro)
    }
    @Test fun erroDeSenhaOuConfirmacaoNaoExecutaCadastro() = runTest {
        val auth = AuthFake(); val vm = ContaViewModel(auth)
        vm.cadastrar("Ana", "ana@example.org", "123456", "654321"); runCurrent()
        assertEquals(0, auth.chamadas); assertTrue(vm.operacao.value.mensagem!!.contains("não corresponde"))
    }
}
