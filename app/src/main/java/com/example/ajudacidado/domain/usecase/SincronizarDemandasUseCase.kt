package com.example.ajudacidado.domain.usecase

import com.example.ajudacidado.domain.repository.*
import kotlinx.coroutines.CancellationException

class SincronizarDemandasUseCase(private val local: ReplicaLocal, private val nuvem: NuvemDemandas,
    private val uidAtual: () -> String?) {
    suspend operator fun invoke(uid: String): Boolean {
        if (uidAtual() != uid) return true // fila de outra conta permanece intacta
        var sucesso = true
        for (alteracao in local.pendentes(uid)) {
            if (uidAtual() != uid) return true
            check(alteracao.uid == uid)
            try {
                val resultado = nuvem.enviar(alteracao)
                require(resultado.remoto.uid == uid && resultado.remoto.id == alteracao.id)
                if (resultado.conflito) local.conflito(alteracao, resultado.remoto)
                else local.confirmar(alteracao, resultado.remoto)
            } catch (cancelamento: CancellationException) { throw cancelamento }
            catch (_: Exception) { local.falha(alteracao); sucesso = false }
        }
        if (uidAtual() != uid) return true
        try { local.receber(uid, nuvem.listar(uid)) }
        catch (cancelamento: CancellationException) { throw cancelamento }
        catch (_: Exception) { sucesso = false }
        return sucesso
    }
}
