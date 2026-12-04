package com.example.ajudacidado.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity

@Entity(tableName = "demandas_conta", primaryKeys = ["ownerUid", "id"])
data class DemandaContaEntity(
    val ownerUid: String,
    @Embedded val registro: DemandaEntity,
    val versaoRemota: Long = 0,
    val atualizadoEm: Long = 0
)

@Entity(tableName = "sync_pendencias", primaryKeys = ["ownerUid", "id"])
data class PendenciaSyncEntity(
    val ownerUid: String,
    val id: String,
    val mutacao: String,
    val versaoBase: Long,
    val excluir: Boolean = false,
    val falha: Boolean = false,
    val conflitoJson: String? = null
)
