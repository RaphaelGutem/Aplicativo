package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.ui.components.*
import com.example.ajudacidado.ui.theme.VozDimens
import com.example.ajudacidado.ui.theme.VozShapes

@Composable
fun TelaNovaDemanda(
    viewModel: NovaDemandaViewModel,
    onVoltar: () -> Unit,
    onSalvar: (String, String, Categoria, String, (Boolean) -> Unit) -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    var formulario by remember { mutableStateOf(!viewModel.disponivel) }
    var rascunhoRevisao by remember { mutableStateOf<RascunhoDemanda?>(null) }
    var consentiuEnvio by remember { mutableStateOf(false) }
    if (formulario) {
        TelaCadastroDemanda(onSalvar, onVoltar,
            rascunhoInicial = rascunhoRevisao,
            aviso = if (viewModel.disponivel) "Revise os dados. Nada será registrado até você tocar em Registrar demanda."
                else "IA não configurada. Este cadastro é manual; nenhum relato será enviado a um serviço de IA.",
            onAssistente = { formulario = false }
        )
        return
    }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Nova demanda", onBack = onVoltar)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(VozDimens.pageHorizontal),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Conte o que aconteceu", style = MaterialTheme.typography.headlineMedium)
            Text("O assistente ajuda a organizar o relato. Você revisa e confirma antes de salvar.")
            if (!viewModel.disponivel) {
                InfoCard(Modifier.fillMaxWidth()) { Text("Assistente de IA indisponível: ainda não existe um backend configurado. Nenhuma conversa com IA foi iniciada.", Modifier.padding(18.dp)) }
            } else if (!consentiuEnvio) {
                InfoCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ao continuar, somente as mensagens desta conversa serão enviadas ao serviço configurado. Evite nomes, documentos ou dados sensíveis. A IA pode errar; revise o resumo.")
                        PrimaryButton("Permitir envio das mensagens", { consentiuEnvio = true }, Modifier.fillMaxWidth())
                    }
                }
            }
            estado.mensagens.forEach { mensagem ->
                InfoCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(if (mensagem.papel == PapelMensagem.USUARIO) "Você" else "Assistente", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(mensagem.texto)
                    }
                }
            }
            OutlinedTextField(estado.entrada, viewModel::atualizarEntrada,
                label = { Text("Descreva o problema") }, modifier = Modifier.fillMaxWidth(),
                minLines = 3, maxLines = 5, shape = VozShapes.field,
                enabled = viewModel.disponivel && consentiuEnvio && !estado.enviando)
            PrimaryButton(if (estado.enviando) "Consultando…" else "Enviar mensagem", viewModel::enviar,
                Modifier.fillMaxWidth(), enabled = viewModel.disponivel && consentiuEnvio && !estado.enviando && estado.entrada.isNotBlank())
            estado.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            if (estado.rascunho?.revisavel() == true) {
                val rascunho = estado.rascunho!!
                InfoCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resumo para revisão", style = MaterialTheme.typography.titleMedium)
                        Text(rascunho.titulo)
                        Text(rascunho.descricao)
                        Text("Categoria sugerida: ${rascunho.categoria!!.label()}")
                        Text("Localização: ${rascunho.localizacao.ifBlank { "Não informada" }}")
                    }
                }
                PrimaryButton("Revisar e corrigir dados", { rascunhoRevisao = rascunho; formulario = true }, Modifier.fillMaxWidth())
            }
            SecondaryButton("Preencher manualmente", { formulario = true }, Modifier.fillMaxWidth())
        }
    }
}
