package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.domain.model.Cidadao
import com.example.ajudacidado.domain.usecase.ResultadoCadastroCidadao
import com.example.ajudacidado.domain.usecase.ValidarCidadaoUseCase
import com.example.ajudacidado.ui.components.*
import com.example.ajudacidado.ui.theme.VozDimens

@Composable
fun TelaCadastroCidadao(
    onVoltar: () -> Unit,
    onCadastrar: (Cidadao, (ResultadoCadastroCidadao) -> Unit) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var tentouSalvar by remember { mutableStateOf(false) }
    var salvando by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<ResultadoCadastroCidadao?>(null) }
    val validar = remember { ValidarCidadaoUseCase() }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Cadastro de cidadão", onBack = onVoltar)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = VozDimens.pageHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Seu perfil na cidade", style = MaterialTheme.typography.headlineMedium)
            Text("Salve seu nome e e-mail neste dispositivo. O acesso continua demonstrativo, sem criação de conta on-line ou envio de e-mail.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (resultado == ResultadoCadastroCidadao.SUCESSO) {
                InfoCard(Modifier.fillMaxWidth()) {
                    Text("Perfil local cadastrado. Seus dados estarão disponíveis na tela Perfil.", Modifier.padding(20.dp).semantics { liveRegion = LiveRegionMode.Polite })
                }
                PrimaryButton("Voltar ao login", onVoltar, Modifier.fillMaxWidth())
            } else {
                AppTextField(nome, { nome = it; resultado = null }, "Nome", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.PersonOutline, isError = tentouSalvar && !validar.nomeValido(nome))
                if (tentouSalvar && !validar.nomeValido(nome)) Text("Informe seu nome.", color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                AppTextField(email, { email = it; resultado = null }, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Email, isError = tentouSalvar && !validar.emailValido(email))
                if (tentouSalvar && !validar.emailValido(email)) Text("Informe um e-mail válido.", color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                PrimaryButton(if (salvando) "Salvando…" else "Cadastrar perfil local", {
                    tentouSalvar = true
                    val cidadao = Cidadao(nome, email)
                    if (validar(cidadao)) {
                        salvando = true
                        onCadastrar(cidadao) { resposta -> resultado = resposta; salvando = false }
                    }
                }, Modifier.fillMaxWidth(), enabled = !salvando)
                val mensagem = when (resultado) {
                    ResultadoCadastroCidadao.JA_EXISTE -> "Já existe um perfil local neste dispositivo. Seus dados anteriores foram preservados. Volte ao login para acessá-lo."
                    ResultadoCadastroCidadao.FALHA -> "Não foi possível salvar o perfil. Tente novamente."
                    else -> null
                }
                if (mensagem != null) Text(mensagem, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
    }
}
