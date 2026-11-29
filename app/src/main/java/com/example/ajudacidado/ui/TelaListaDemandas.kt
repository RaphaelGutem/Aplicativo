package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.ui.design.VozCidadaSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaListaDemandas(
    demandas: List<Demanda>,
    onVoltar: () -> Unit = {},
    onSelecionarDemanda: (Demanda) -> Unit
) {
    var busca by remember { mutableStateOf("") }
    var categoriaSelecionada by remember { mutableStateOf<Categoria?>(null) }
    var statusSelecionado by remember { mutableStateOf<StatusDemanda?>(null) }
    var categoriaExpandida by remember { mutableStateOf(false) }
    var statusExpandido by remember { mutableStateOf(false) }
    val demandasFiltradas = demandas.filter { demanda ->
        demanda.titulo.contains(busca, ignoreCase = true) &&
            (categoriaSelecionada == null || demanda.categoria == categoriaSelecionada) &&
            (statusSelecionado == null || demanda.status == statusSelecionado)
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = VozCidadaSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.padding(top = VozCidadaSpacing.medium), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Minhas demandas", style = MaterialTheme.typography.headlineMedium)
                Text("Acompanhe e consulte os registros da sua comunidade.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("${demandas.size}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer); Text("demandas registradas", style = MaterialTheme.typography.bodyMedium) }
                    Text("Organize por filtros", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            OutlinedTextField(value = busca, onValueChange = { busca = it }, label = { Text("Buscar por título") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    AssistChip(onClick = { categoriaExpandida = true }, label = { Text(categoriaSelecionada?.name?.replace("_", " ") ?: "Categoria") })
                    DropdownMenu(expanded = categoriaExpandida, onDismissRequest = { categoriaExpandida = false }) {
                        DropdownMenuItem(text = { Text("Todas") }, onClick = { categoriaSelecionada = null; categoriaExpandida = false })
                        Categoria.entries.forEach { categoria -> DropdownMenuItem(text = { Text(categoria.name.replace("_", " ")) }, onClick = { categoriaSelecionada = categoria; categoriaExpandida = false }) }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    AssistChip(onClick = { statusExpandido = true }, label = { Text(statusSelecionado?.name?.replace("_", " ") ?: "Status") })
                    DropdownMenu(expanded = statusExpandido, onDismissRequest = { statusExpandido = false }) {
                        DropdownMenuItem(text = { Text("Todos") }, onClick = { statusSelecionado = null; statusExpandido = false })
                        StatusDemanda.entries.forEach { status -> DropdownMenuItem(text = { Text(status.name.replace("_", " ")) }, onClick = { statusSelecionado = status; statusExpandido = false }) }
                    }
                }
            }
            if (demandasFiltradas.isEmpty()) {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (demandas.isEmpty()) "Sua lista está começando" else "Nenhum resultado encontrado", style = MaterialTheme.typography.titleLarge)
                        Text(if (demandas.isEmpty()) "Registre uma demanda na Home para acompanhar sua cidade." else "Ajuste a busca ou os filtros para encontrar outra demanda.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(demandasFiltradas, key = { it.id }) { demanda ->
                        Card(onClick = { onSelecionarDemanda(demanda) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(demanda.categoria.name.replace("_", " "), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(demanda.status.name.replace("_", " "), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(demanda.titulo, style = MaterialTheme.typography.titleMedium)
                                Text(demanda.descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                Text("Prioridade: ${demanda.prioridade.name.replace("_", " ")}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
