package com.example.ajudacidado.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.ui.components.AppTextField
import com.example.ajudacidado.ui.components.AppTopBar
import com.example.ajudacidado.ui.components.CategoryChip
import com.example.ajudacidado.ui.components.DemandListItem
import com.example.ajudacidado.ui.components.EmptyState
import com.example.ajudacidado.ui.components.InfoCard
import com.example.ajudacidado.ui.components.label
import com.example.ajudacidado.ui.theme.VozDimens

@Composable
fun TelaListaDemandas(demandas: List<Demanda>, onVoltar: () -> Unit = {}, onSelecionarDemanda: (Demanda) -> Unit) {
    var busca by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf<Categoria?>(null) }
    var status by remember { mutableStateOf<StatusDemanda?>(null) }
    var categoriasAbertas by remember { mutableStateOf(false) }
    var statusAbertos by remember { mutableStateOf(false) }
    val filtradas = demandas.filter { it.titulo.contains(busca, true) && (categoria == null || it.categoria == categoria) && (status == null || it.status == status) }

    Column(Modifier.fillMaxSize()) {
        AppTopBar("Minhas demandas", onBack = onVoltar)
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = VozDimens.pageHorizontal), contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text("Acompanhe cada solicitação da sua comunidade.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { InfoCard(Modifier.fillMaxWidth()) { Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) { Text("${demandas.size}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text("demandas\nregistradas", style = MaterialTheme.typography.bodyMedium) } } }
            item { AppTextField(busca, { busca = it }, "Buscar demanda", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Search) }
            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryChip(categoria?.label() ?: "Categorias", categoria != null) { categoriasAbertas = true }
                    CategoryChip(status?.label() ?: "Status", status != null) { statusAbertos = true }
                }
                DropdownMenu(categoriasAbertas, { categoriasAbertas = false }) {
                    DropdownMenuItem({ Text("Todas as categorias") }, { categoria = null; categoriasAbertas = false })
                    Categoria.entries.forEach { item -> DropdownMenuItem({ Text(item.label()) }, { categoria = item; categoriasAbertas = false }) }
                }
                DropdownMenu(statusAbertos, { statusAbertos = false }) {
                    DropdownMenuItem({ Text("Todos os status") }, { status = null; statusAbertos = false })
                    StatusDemanda.entries.forEach { item -> DropdownMenuItem({ Text(item.label()) }, { status = item; statusAbertos = false }) }
                }
            }
            if (filtradas.isEmpty()) item { EmptyState(if (demandas.isEmpty()) "Ainda não há demandas" else "Nenhum resultado", if (demandas.isEmpty()) "Registre uma nova demanda para ela aparecer aqui." else "Ajuste os filtros para encontrar outra solicitação.") }
            else items(filtradas, key = { it.id }) { DemandListItem(it, { onSelecionarDemanda(it) }) }
        }
    }
}
