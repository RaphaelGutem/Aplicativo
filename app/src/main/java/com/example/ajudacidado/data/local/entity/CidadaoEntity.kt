package com.example.ajudacidado.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cidadaos")
data class CidadaoEntity(
    @PrimaryKey val id: Int = 1,
    val nome: String,
    val email: String
)
