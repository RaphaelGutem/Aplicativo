package com.example.ajudacidado.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // A versão 2 foi publicada sem alteração de esquema. A migração
            // explícita preserva instalações que ainda possuem a versão 1.
        }
    }

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "voz_cidadao.db"
            ).addMigrations(MIGRATION_1_2).build().also {
                INSTANCE = it
            }
        }
    }
}
