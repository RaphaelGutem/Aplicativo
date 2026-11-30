package com.example.ajudacidado.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ajudacidado.data.local.entity.CidadaoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CidadaoDao {
    @Query("SELECT * FROM cidadaos WHERE id = 1")
    fun observarAtual(): Flow<CidadaoEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserir(cidadao: CidadaoEntity): Long
}
