package com.example.ajudacidado.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ajudacidado.data.local.entity.DemandaEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DemandaDaoInstrumentedTest {

    private lateinit var database: AppDatabase

    @Before
    fun criarBanco() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun fecharBanco() {
        database.close()
    }

    @Test
    fun persisteBuscaListaOrdenaEExcluiDemanda() = runBlocking {
        val dao = database.demandaDao()
        val antiga = demanda(id = "antiga", dataCriacao = 1L)
        val recente = demanda(id = "recente", dataCriacao = 2L)

        dao.inserir(antiga)
        dao.inserir(recente)

        assertEquals(recente, dao.buscarPorId("recente"))
        assertEquals(listOf(recente, antiga), dao.listarTodas())

        dao.excluirPorId("recente")

        assertNull(dao.buscarPorId("recente"))
    }

    private fun demanda(id: String, dataCriacao: Long) = DemandaEntity(
        id = id,
        titulo = "Título",
        descricao = "Descrição",
        categoria = "OUTROS",
        prioridade = "MEDIA",
        status = "RECEBIDA",
        localizacao = null,
        dataCriacao = dataCriacao
    )
}
