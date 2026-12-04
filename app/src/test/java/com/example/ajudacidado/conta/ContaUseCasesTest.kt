package com.example.ajudacidado.conta

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.usecase.ContaUseCases
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ContaUseCasesTest {
    private fun falha(esperado: ErroConta, bloco: suspend () -> Unit) = runBlocking {
        try { bloco(); fail("Deveria rejeitar") } catch (e: FalhaConta) { assertEquals(esperado, e.codigo) }
    }
    @Test fun cadastroNormalizaNomeEmailENaoModificaSenha() = runBlocking {
        val auth = AuthFake(); ContaUseCases(auth).cadastrar(" Ana ", " ANA@EXAMPLE.ORG ", " senha ", " senha ")
        assertEquals("Ana", auth.usuario.value!!.nome); assertEquals("ana@example.org", auth.emailRecebido)
        assertEquals(" senha ", auth.senhaRecebida); assertEquals(1, auth.chamadas)
    }
    @Test fun camposObrigatoriosNaoChamamServico() {
        val auth = AuthFake(); val uc = ContaUseCases(auth)
        falha(ErroConta.CAMPOS) { uc.cadastrar(" ", "ana@example.org", "123456", "123456") }
        falha(ErroConta.CAMPOS) { uc.entrar("ana@example.org", " ") }
        falha(ErroConta.CAMPOS) { uc.atualizarNome(" ") }
        assertEquals(0, auth.chamadas)
    }
    @Test fun emailInvalidoBloqueiaCadastroLoginERecuperacao() {
        val auth = AuthFake(); val uc = ContaUseCases(auth)
        falha(ErroConta.EMAIL) { uc.cadastrar("Ana", "ana@", "123456", "123456") }
        falha(ErroConta.EMAIL) { uc.entrar("ana@", "123456") }
        falha(ErroConta.EMAIL) { uc.redefinir("ana@") }
        assertEquals(0, auth.chamadas)
    }
    @Test fun senhaCincoRejeitadaSeisAceitaLimiteSuperiorTambemValidado() = runBlocking {
        val auth = AuthFake(); val uc = ContaUseCases(auth)
        falha(ErroConta.SENHA) { uc.cadastrar("Ana", "ana@example.org", "12345", "12345") }
        falha(ErroConta.SENHA) { uc.cadastrar("Ana", "ana@example.org", "s".repeat(4097), "s".repeat(4097)) }
        uc.cadastrar("Ana", "ana@example.org", "123456", "123456")
        assertEquals(1, auth.chamadas)
    }
    @Test fun confirmacaoDivergenteNaoCriaConta() {
        val auth = AuthFake()
        falha(ErroConta.CONFIRMACAO) { ContaUseCases(auth).cadastrar("Ana", "ana@example.org", "123456", "654321") }
        assertEquals(0, auth.chamadas)
    }
    @Test fun errosDoServicoSaoPropagadosSemTransformarFalhaEmSucesso() {
        for (erro in listOf(ErroConta.EMAIL_EM_USO, ErroConta.CONEXAO, ErroConta.CREDENCIAIS, ErroConta.LIMITE)) {
            val auth = AuthFake().also { it.erro = erro }
            falha(erro) { ContaUseCases(auth).entrar("ana@example.org", "123456") }
            assertNull(auth.usuario.value)
        }
    }
    @Test fun recuperacaoEEdicaoDelegamValoresValidados() = runBlocking {
        val auth = AuthFake(); val uc = ContaUseCases(auth)
        uc.entrar("ANA@EXAMPLE.ORG", "123456"); uc.atualizarNome(" Ana Silva "); uc.redefinir(" ANA@EXAMPLE.ORG ")
        assertEquals("Ana Silva", auth.usuario.value!!.nome); assertEquals("ana@example.org", auth.emailRecebido)
    }
}
