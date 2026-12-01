package com.example.ajudacidado.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.ajudacidado.data.local.dao.DemandaDao
import com.example.ajudacidado.data.local.entity.DemandaEntity
import com.example.ajudacidado.data.local.entity.CidadaoEntity
import com.example.ajudacidado.data.local.dao.CidadaoDao

@Database(
    entities = [DemandaEntity::class, CidadaoEntity::class,
        com.example.ajudacidado.data.local.entity.DemandaContaEntity::class,
        com.example.ajudacidado.data.local.entity.PendenciaSyncEntity::class],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun demandaDao(): DemandaDao
    abstract fun cidadaoDao(): CidadaoDao
    abstract fun contaDemandaDao(): com.example.ajudacidado.data.local.dao.ContaDemandaDao
}
