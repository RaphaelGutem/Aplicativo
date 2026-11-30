
package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Categoria
import com.example.ajudacidado.domain.model.RascunhoDemanda
import androidx.compose.material3.MaterialTheme
import com.example.ajudacidado.ui.components.AppTopBar
import com.example.ajudacidado.ui.components.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaCadastroDemanda(
    onSalvar: (
        String,
        String,
        Categoria,
        String,
        (Boolean) -> Unit
    ) -> Unit,
    onVoltar: () -> Unit = {},
    rascunhoInicial: RascunhoDemanda? = null,
    aviso: String? = null,
    onAssistente: (() -> Unit)? = null
) {
    var titulo by remember { mutableStateOf(rascunhoInicial?.titulo ?: "") }
    var descricao by remember { mutableStateOf(rascunhoInicial?.descricao ?: "") }
    var localizacao by remember { mutableStateOf(rascunhoInicial?.localizacao ?: "") }
    var erroAoSalvar by remember { mutableStateOf(false) }
    var salvando by remember { mutableStateOf(false) }

    var categoriaSelecionada by remember {
        mutableStateOf(rascunhoInicial?.categoria ?: Categoria.OUTROS)
    }

    var menuAberto by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar("Nova demanda", onBack = onVoltar)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text("Registre um problema ou necessidade da comunidade.")

            aviso?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            onAssistente?.let { abrir -> androidx.compose.material3.TextButton(onClick = abrir) { Text("Sobre o assistente de IA") } }

            OutlinedTextField(
                value = titulo,
                onValueChange = {
                    titulo = it
                    erroAoSalvar = false
                },
                label = { Text("Título") },
                placeholder = { Text("Ex.: Buraco na rua") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = descricao,
                onValueChange = {
                    descricao = it
                    erroAoSalvar = false
                },
                label = { Text("Descrição") },
                placeholder = {
                    Text("Descreva o problema detalhadamente")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            Column {
                Button(
                    onClick = { menuAberto = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Categoria: ${
                            categoriaSelecionada.label()
                        }"
                    )
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = {
                        menuAberto = false
                    }
                ) {
                    Categoria.entries.forEach { categoria ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    categoria.label()
                                )
                            },
                            onClick = {
                                categoriaSelecionada = categoria
                                menuAberto = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = localizacao,
                onValueChange = { localizacao = it },
                label = { Text("Localização") },
                placeholder = {
                    Text("Rua, bairro ou local")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    if (
                        !salvando && titulo.isNotBlank() &&
                        descricao.isNotBlank()
                    ) {
                        salvando = true
                        onSalvar(
                            titulo.trim(),
                            descricao.trim(),
                            categoriaSelecionada,
                            localizacao.trim()
                        ) { sucesso ->
                            salvando = false
                            if (sucesso) {
                                titulo = ""
                                descricao = ""
                                localizacao = ""
                                categoriaSelecionada = Categoria.OUTROS
                            } else {
                                erroAoSalvar = true
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !salvando && titulo.isNotBlank() &&
                        descricao.isNotBlank()
            ) {
                Text(if (salvando) "Salvando…" else "Registrar demanda")
            }

            if (erroAoSalvar) {
                Text(
                    text = "Não foi possível registrar a demanda. Tente novamente.",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
