package com.example.ajudacidado.data.remote

import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(private val auth: FirebaseAuth?) : AuthRepository {
    override val configurado get() = auth != null
    private val estado = MutableStateFlow(auth?.currentUser?.dominio())
    override val usuario = estado.asStateFlow()
    private var geracao = 0
    private var autenticando = false
    private val mutex = Mutex()
    private val listener = FirebaseAuth.AuthStateListener { if (!autenticando) estado.value = it.currentUser?.dominio() }
    init { auth?.addAuthStateListener(listener) }
    private fun servico() = auth ?: throw FalhaConta(ErroConta.CONFIGURACAO)
    private suspend fun executar(acao: suspend () -> Unit) {
        try { acao() }
        catch (e: CancellationException) { throw e }
        catch (e: FalhaConta) { throw e }
        catch (e: Exception) {
            android.util.Log.e(
                "FirebaseAuthRepository",
                "Exceção original: ${e.javaClass.name}",
                e
            )
            val erro = when (e) {
                is FirebaseNetworkException -> ErroConta.CONEXAO
                is FirebaseTooManyRequestsException -> ErroConta.LIMITE
                is FirebaseAuthWeakPasswordException -> ErroConta.SENHA
                is FirebaseAuthUserCollisionException -> ErroConta.EMAIL_EM_USO
                is FirebaseAuthInvalidCredentialsException -> if (e.errorCode == "ERROR_INVALID_EMAIL") ErroConta.EMAIL else ErroConta.CREDENCIAIS
                is FirebaseAuthInvalidUserException -> ErroConta.CREDENCIAIS
                else -> ErroConta.SERVICO
            }
            throw FalhaConta(erro)
        }
    }
    private suspend fun autenticar(acao: suspend () -> Unit) = executar {
        mutex.withLock {
            val atual = geracao
            autenticando = true
            try {
                // Tasks de login Firebase não são canceláveis: aguardar conclusão
                // impede que resposta antiga reabra uma sessão após sair.
                withContext(NonCancellable) { acao() }
                if (atual != geracao) throw FalhaConta(ErroConta.SESSAO)
            } finally {
                if (atual != geracao) auth?.signOut()
                autenticando = false
                estado.value = auth?.currentUser?.dominio()
            }
        }
    }
    override suspend fun cadastrar(nome: String, email: String, senha: String) = autenticar {
        val user = servico().createUserWithEmailAndPassword(email, senha).await().user ?: throw FalhaConta(ErroConta.SERVICO)
        try { user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(nome).build()).await() }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { throw FalhaConta(ErroConta.PERFIL_PENDENTE) }
    }
    override suspend fun entrar(email: String, senha: String) = autenticar {
        servico().signInWithEmailAndPassword(email, senha).await().user ?: throw FalhaConta(ErroConta.SERVICO)
        Unit
    }
    override suspend fun redefinir(email: String) = executar {
        try { servico().sendPasswordResetEmail(email).await() }
        catch (_: FirebaseAuthInvalidUserException) { /* mesma confirmação, sem enumerar contas */ }
    }
    override suspend fun atualizarNome(nome: String) = executar {
        val atual = geracao
        val user = servico().currentUser ?: throw FalhaConta(ErroConta.SESSAO)
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(nome).build()).await()
        if (atual == geracao && auth?.currentUser?.uid == user.uid) estado.value = user.dominio()
    }
    override fun sair() { geracao++; auth?.signOut(); estado.value = null }
    fun fechar() { auth?.removeAuthStateListener(listener) }
    private fun FirebaseUser.dominio() = UsuarioConta(uid, displayName.orEmpty(), email.orEmpty(), isEmailVerified)
}
