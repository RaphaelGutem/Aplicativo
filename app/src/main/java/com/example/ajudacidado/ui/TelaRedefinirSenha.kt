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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.ui.components.AppTextField
import com.example.ajudacidado.ui.components.AppTopBar
import com.example.ajudacidado.ui.components.InfoCard
import com.example.ajudacidado.ui.components.PrimaryButton
import com.example.ajudacidado.ui.theme.VozDimens

@Composable
fun TelaRedefinirSenha(onVoltar: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var tentouEnviar by remember { mutableStateOf(false) }
    var exibiuOrientacao by remember { mutableStateOf(false) }
    val invalido = tentouEnviar && email.isBlank()

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = "Redefinir senha", onBack = onVoltar)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = VozDimens.pageHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Recupere o acesso", style = MaterialTheme.typography.headlineMedium)
            Text("Este acesso é demonstrativo. Confira as orientações abaixo; nenhuma senha será alterada.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            AppTextField(email, { email = it; exibiuOrientacao = false }, "E-mail ou usuário", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Email, isError = invalido)
            if (invalido) Text("Informe seu e-mail ou usuário.", Modifier.semantics { error("Informe seu e-mail ou usuário."); liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            PrimaryButton("Continuar", { tentouEnviar = true; exibiuOrientacao = email.isNotBlank() }, Modifier.fillMaxWidth())
            if (exibiuOrientacao) InfoCard(Modifier.fillMaxWidth()) {
                Text("No MVP demonstrativo não há envio de e-mail nem alteração de senha. Nenhuma solicitação foi enviada.", Modifier.padding(20.dp).semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
