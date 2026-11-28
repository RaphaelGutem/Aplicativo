package com.example.ajudacidado.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.ajudacidado.data.local.dao.DemandaDao
import com.example.ajudacidado.data.local.entity.DemandaEntity

@Database(
    entities = [DemandaEntity::class],
    // A versão 2 já foi publicada com este mesmo esquema. Mantê-la evita que
    // instalações existentes tentem fazer downgrade para a versão 1.
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun demandaDao(): DemandaDao
}
