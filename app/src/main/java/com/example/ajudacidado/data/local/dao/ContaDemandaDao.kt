package com.example.ajudacidado.data.local.dao

import androidx.room.*
import com.example.ajudacidado.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContaDemandaDao {
    @Query("SELECT DISTINCT ownerUid FROM demandas_conta")
    suspend fun proprietarios(): List<String>
    @Query("SELECT * FROM demandas_conta WHERE ownerUid = :uid ORDER BY dataCriacao DESC")
    fun observar(uid: String): Flow<List<DemandaContaEntity>>
    @Query("SELECT * FROM demandas_conta WHERE ownerUid = :uid ORDER BY dataCriacao DESC")
    suspend fun listar(uid: String): List<DemandaContaEntity>
    @Query("SELECT * FROM demandas_conta WHERE ownerUid = :uid AND id = :id")
    suspend fun buscar(uid: String, id: String): DemandaContaEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(demanda: DemandaContaEntity)
    @Query("DELETE FROM demandas_conta WHERE ownerUid = :uid AND id = :id")
    suspend fun excluir(uid: String, id: String)
    @Query("SELECT * FROM sync_pendencias WHERE ownerUid = :uid")
    suspend fun pendencias(uid: String): List<PendenciaSyncEntity>
    @Query("SELECT * FROM sync_pendencias WHERE ownerUid = :uid")
    fun observarPendencias(uid: String): Flow<List<PendenciaSyncEntity>>
    @Query("SELECT * FROM sync_pendencias WHERE ownerUid = :uid AND id = :id")
    suspend fun pendencia(uid: String, id: String): PendenciaSyncEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarPendencia(pendencia: PendenciaSyncEntity)
    @Query("DELETE FROM sync_pendencias WHERE ownerUid = :uid AND id = :id")
    suspend fun removerPendencia(uid: String, id: String)
    @Query("SELECT * FROM demandas ORDER BY dataCriacao DESC")
    fun observarLegadas(): Flow<List<DemandaEntity>>
}
