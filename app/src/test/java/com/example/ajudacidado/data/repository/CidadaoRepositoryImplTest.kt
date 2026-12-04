package com.example.ajudacidado.data.repository

import com.example.ajudacidado.data.local.dao.CidadaoDao
import com.example.ajudacidado.data.local.entity.CidadaoEntity
import com.example.ajudacidado.domain.model.Cidadao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CidadaoRepositoryImplTest {
    @Test
    fun mapeiaPerfilEInformaConflitoSemSobrescrever() = runTest {
        val perfil = MutableStateFlow<CidadaoEntity?>(null)
        val dao = object : CidadaoDao {
            override fun observarAtual() = perfil
            override suspend fun inserir(cidadao: CidadaoEntity): Long {
                if (perfil.value != null) return -1L
                perfil.value = cidadao
                return 1L
            }
        }
        val repository = CidadaoRepositoryImpl(dao)
        assertNull(repository.observarAtual().first())
        val original = Cidadao("Ana", "ana@example.org")
        assertTrue(repository.cadastrar(original))
        assertEquals(original, repository.observarAtual().first())
        assertFalse(repository.cadastrar(Cidadao("Outra", "outra@example.org")))
        assertEquals(original, repository.observarAtual().first())
    }
}
