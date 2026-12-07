package com.example.ajudacidado.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ajudacidado.domain.model.*
import com.example.ajudacidado.ui.components.*
import com.example.ajudacidado.ui.theme.VozDimens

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
        TelaCadastroDemanda(
            onSalvar,
            onVoltar,
            rascunhoInicial = rascunhoRevisao,
            aviso = if (viewModel.disponivel) {
                "Revise os dados. Nada será registrado até você tocar em Registrar demanda."
            } else {
                "IA não configurada. Este cadastro é manual; nenhum relato será enviado a um serviço de IA."
            },
            onAssistente = { formulario = false }
        )
        return
    }

    val listState = rememberLazyListState()
    val imeBottomPx = WindowInsets.ime.getBottom(LocalDensity.current)
    val podeDigitar = viewModel.disponivel && consentiuEnvio && !estado.enviando
    val podeEnviar = podeDigitar && estado.entrada.isNotBlank()

    // Só libera o card "Resumo para revisão" DEPOIS que a Lora concluir todas as perguntas (incluindo "quanto tempo")
    val loraConcluiuColeta = estado.mensagens.any {
        it.papel != PapelMensagem.USUARIO &&
                (it.texto.contains("Anotei tudo aqui", ignoreCase = true) ||
                        it.texto.contains("Confere se está certinho", ignoreCase = true) ||
                        it.texto.contains("Posso confirmar e enviar", ignoreCase = true))
    }
    val mostrarResumoRevisao = estado.rascunho?.revisavel() == true && loraConcluiuColeta

    LaunchedEffect(estado.mensagens.size, estado.enviando, mostrarResumoRevisao, imeBottomPx) {
        val totalItens = listState.layoutInfo.totalItemsCount
        if (totalItens > 0) {
            listState.animateScrollToItem(totalItens - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        AppTopBar("Nova demanda", onBack = onVoltar)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VozDimens.pageHorizontal, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Assistente Lora",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Surface(
                onClick = { formulario = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Preencher manual",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = VozDimens.pageHorizontal,
                end = VozDimens.pageHorizontal,
                top = 8.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Conte o que aconteceu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "A Lora ajuda a organizar o relato. Você revisa e confirma antes de salvar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!viewModel.disponivel) {
                item {
                    InfoCard(Modifier.fillMaxWidth()) {
                        Text(
                            text = "Assistente de IA indisponível: ainda não existe um backend configurado. Nenhuma conversa com IA foi iniciada.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else if (!consentiuEnvio) {
                item {
                    InfoCard(Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Ao continuar, somente as mensagens desta conversa serão enviadas ao serviço configurado. Evite nomes, documentos ou dados sensíveis. A IA pode errar; revise o resumo.",
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 20.sp
                            )
                            PrimaryButton(
                                "Permitir envio das mensagens",
                                { consentiuEnvio = true },
                                Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            itemsIndexed(estado.mensagens) { index, mensagem ->
                val ehUsuario = mensagem.papel == PapelMensagem.USUARIO
                val ehUltimaMensagem = index == estado.mensagens.lastIndex
                val avisoEncerrado = !ehUsuario &&
                        ehUltimaMensagem &&
                        mensagem.texto.contains("atendimento já foi encerrado", ignoreCase = true)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (ehUsuario) Alignment.End else Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 315.dp),
                        shape = if (ehUsuario) {
                            RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 6.dp
                            )
                        } else {
                            RoundedCornerShape(
                                topStart = 6.dp,
                                topEnd = 20.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 20.dp
                            )
                        },
                        color = if (ehUsuario) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = if (ehUsuario) {
                            null
                        } else {
                            BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        },
                        shadowElevation = if (ehUsuario) 0.dp else 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!ehUsuario) {
                                Text(
                                    text = "Lora",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (!ehUsuario && mensagem.texto.contains("•")) {
                                ConteudoResumoLora(mensagem.texto)
                            } else {
                                Text(
                                    text = formatarTextoLora(mensagem.texto),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (ehUsuario) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    lineHeight = 21.sp
                                )
                            }
                        }
                    }

                    if (avisoEncerrado) {
                        Surface(
                            onClick = { viewModel.limpar() },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Limpar conversa",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (estado.enviando) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 6.dp,
                                topEnd = 20.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 20.dp
                            ),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Lora está analisando…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            estado.erro?.let { mensagemErro ->
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = mensagemErro,
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            if (mostrarResumoRevisao) {
                val rascunho = estado.rascunho!!
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Resumo para revisão",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = rascunho.categoria!!.label(),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )

                            Text(
                                text = rascunho.titulo,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = rascunho.descricao,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Localização: ${rascunho.localizacao.ifBlank { "Não informada" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(2.dp))

                            PrimaryButton(
                                "Revisar e corrigir dados",
                                {
                                    rascunhoRevisao = rascunho
                                    formulario = true
                                },
                                Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VozDimens.pageHorizontal, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = estado.entrada,
                    onValueChange = viewModel::atualizarEntrada,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = if (consentiuEnvio) {
                                "Descreva o problema…"
                            } else {
                                "Permita o envio acima para conversar"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    minLines = 1,
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    enabled = podeDigitar,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (podeEnviar) viewModel.enviar()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                FilledIconButton(
                    onClick = viewModel::enviar,
                    enabled = podeEnviar,
                    modifier = Modifier.size(50.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar mensagem",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoResumoLora(textoBruto: String) {
    val linhas = textoBruto.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val itens = mutableListOf<Pair<String, String>>()
    val cabecalho = mutableListOf<String>()
    val rodape = mutableListOf<String>()

    for (linha in linhas) {
        if (linha.startsWith("•")) {
            val semBullet = linha.removePrefix("•").replace("**", "").trim()
            val idxDoisPontos = semBullet.indexOf(":")
            if (idxDoisPontos > 0) {
                val rotulo = semBullet.substring(0, idxDoisPontos).trim()
                val valor = semBullet.substring(idxDoisPontos + 1).trim()
                itens.add(rotulo to valor)
            } else {
                itens.add("" to semBullet)
            }
        } else if (itens.isEmpty()) {
            cabecalho.add(linha)
        } else {
            rodape.add(linha)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (cabecalho.isNotEmpty()) {
            Text(
                text = formatarTextoLora(cabecalho.joinToString("\n")),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
        }

        if (itens.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itens.forEachIndexed { idx, (rotulo, valor) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (rotulo.isNotEmpty()) {
                                Text(
                                    text = rotulo.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = valor,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (idx < itens.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }

        if (rodape.isNotEmpty()) {
            Text(
                text = formatarTextoLora(rodape.joinToString("\n")),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
        }
    }
}

private fun formatarTextoLora(texto: String): AnnotatedString {
    val regex = Regex("""\*\*(.+?)\*\*|\*(.+?)\*""")
    return buildAnnotatedString {
        var ultimoIndice = 0
        for (match in regex.findAll(texto)) {
            if (match.range.first > ultimoIndice) {
                append(texto.substring(ultimoIndice, match.range.first))
            }
            val negrito = match.groups[1]?.value
            val italico = match.groups[2]?.value
            if (negrito != null) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(negrito)
                }
            } else if (italico != null) {
                withStyle(
                    SpanStyle(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    )
                ) {
                    append(italico)
                }
            }
            ultimoIndice = match.range.last + 1
        }
        if (ultimoIndice < texto.length) {
            append(texto.substring(ultimoIndice))
        }
    }
}