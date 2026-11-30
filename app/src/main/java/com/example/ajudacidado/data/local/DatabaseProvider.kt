package com.example.ajudacidado.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE demandas ADD COLUMN dataAlteracaoStatus INTEGER")
            db.execSQL("ALTER TABLE demandas ADD COLUMN retencaoAcumuladaMillis INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE demandas ADD COLUMN retencaoVerificacaoElapsed INTEGER")
            db.execSQL("ALTER TABLE demandas ADD COLUMN retencaoVerificacaoBoot INTEGER")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS cidadaos (id INTEGER NOT NULL, nome TEXT NOT NULL, email TEXT NOT NULL, PRIMARY KEY(id))")
        }
    }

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
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also {
                INSTANCE = it
            }
        }
    }
}
