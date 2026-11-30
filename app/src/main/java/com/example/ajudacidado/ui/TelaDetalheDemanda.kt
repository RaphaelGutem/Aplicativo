package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Demanda
import androidx.compose.material3.MaterialTheme
import com.example.ajudacidado.ui.components.AppTopBar
import com.example.ajudacidado.ui.components.label
import com.example.ajudacidado.ui.components.SecondaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDetalheDemanda(
    demanda: Demanda,
    onVoltar: () -> Unit,
    onCancelar: ((Boolean) -> Unit) -> Unit
) {
    var confirmar by remember(demanda.id) { mutableStateOf(false) }
    var cancelando by remember(demanda.id) { mutableStateOf(false) }
    var erro by remember(demanda.id) { mutableStateOf(false) }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { if (!cancelando) confirmar = false },
            title = { Text("Cancelar esta demanda?") },
            text = { Text("A demanda será marcada como Cancelada e ficará disponível por pelo menos 24 horas. Depois, será excluída permanentemente na limpeza automática. Não é possível desfazer o cancelamento nesta versão.") },
            confirmButton = {
                TextButton(enabled = !cancelando, onClick = {
                    cancelando = true
                    onCancelar { sucesso ->
                        cancelando = false
                        confirmar = false
                        erro = !sucesso
                    }
                }) { Text(if (cancelando) "Cancelando…" else "Confirmar cancelamento") }
            },
            dismissButton = { TextButton(enabled = !cancelando, onClick = { confirmar = false }) { Text("Manter demanda") } }
        )
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar("Detalhes da demanda", onBack = onVoltar)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text("Título: ${demanda.titulo}")

                    Text("Descrição: ${demanda.descricao}")

                    Text("Categoria: ${demanda.categoria.label()}")

                    Text("Prioridade: ${demanda.prioridade.label()}")

                    Text("Status: ${demanda.status.label()}")

                    if (demanda.status == com.example.ajudacidado.domain.model.StatusDemanda.CANCELADA ||
                        demanda.status == com.example.ajudacidado.domain.model.StatusDemanda.RECUSADA) {
                        Text("Exclusão automática após 24 horas neste estado. A execução pode ser adiada pelo Android.", style = MaterialTheme.typography.bodySmall)
                    }

                    Text(
                        "Localização: ${
                            demanda.localizacao ?: "Não informada"
                        }"
                    )
                }
            }

            Button(
                onClick = onVoltar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar")
            }
            if (demanda.status.podeCancelar()) {
                SecondaryButton("Cancelar demanda", { erro = false; confirmar = true }, Modifier.fillMaxWidth())
            }
            if (erro) Text(
                "Não foi possível cancelar. A demanda pode ter sido atualizada; volte à lista e tente novamente.",
                Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.error
            )
        }
    }
}
