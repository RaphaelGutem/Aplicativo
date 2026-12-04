package com.example.ajudacidado.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.domain.model.Instante

@Dao
interface DemandaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(demanda: DemandaEntity)

    @Query("SELECT * FROM demandas WHERE id = :id")
    suspend fun buscarPorId(id: String): DemandaEntity?

    @Query("SELECT * FROM demandas ORDER BY dataCriacao DESC")
    suspend fun listarTodas(): List<DemandaEntity>

    @Query("DELETE FROM demandas WHERE id = :id")
    suspend fun excluirPorId(id: String)

    @Query("UPDATE demandas SET status = :cancelada, dataAlteracaoStatus = :data, retencaoAcumuladaMillis = 0, retencaoVerificacaoElapsed = :elapsed, retencaoVerificacaoBoot = :boot WHERE id = :id AND status IN (:permitidos)")
    suspend fun cancelar(id: String, cancelada: String, permitidos: List<String>, data: Long, elapsed: Long, boot: Int?): Int

    @Query("SELECT * FROM demandas WHERE status IN ('CANCELADA', 'RECUSADA')")
    suspend fun listarParaLimpeza(): List<DemandaEntity>

    @Update
    suspend fun atualizar(demanda: DemandaEntity)

    @Transaction
    suspend fun inserirComRegistroEstado(demanda: DemandaEntity, agora: Instante) {
        val anterior = buscarPorId(demanda.id)
        val mesmoEstado = anterior?.status == demanda.status
        inserir(demanda.copy(
            dataAlteracaoStatus = if (mesmoEstado) anterior?.dataAlteracaoStatus else agora.paredeMillis,
            retencaoAcumuladaMillis = if (mesmoEstado) anterior?.retencaoAcumuladaMillis ?: 0 else 0,
            retencaoVerificacaoElapsed = if (mesmoEstado) anterior?.retencaoVerificacaoElapsed else agora.decorridoMillis,
            retencaoVerificacaoBoot = if (mesmoEstado) anterior?.retencaoVerificacaoBoot else agora.inicializacao
        ))
    }

    /** Compara dentro da transação para não excluir um estado/timestamp já alterado. */
    @Transaction
    suspend fun aplicarRetencao(esperada: DemandaEntity, atualizada: DemandaEntity, excluir: Boolean): Int {
        if (esperada.status != "CANCELADA" && esperada.status != "RECUSADA") return 0
        if (buscarPorId(esperada.id) != esperada) return 0
        if (excluir) {
            excluirPorId(esperada.id)
            return 1
        }
        if (atualizada != esperada) atualizar(atualizada)
        return 0
    }
}
