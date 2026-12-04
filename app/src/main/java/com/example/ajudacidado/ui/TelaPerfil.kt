package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.ui.components.AppTopBar
import com.example.ajudacidado.ui.components.InfoCard
import com.example.ajudacidado.ui.components.PrimaryButton
import com.example.ajudacidado.ui.theme.VozDimens
import com.example.ajudacidado.ui.theme.VozShapes
import com.example.ajudacidado.domain.model.Cidadao

@Composable
fun TelaPerfil(onSair: () -> Unit, cidadao: Cidadao? = null) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = "Perfil")
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = VozDimens.pageHorizontal, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(Modifier.size(88.dp), shape = VozShapes.pill, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(Icons.Default.PersonOutline, null, Modifier.padding(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(cidadao?.nome ?: "Yuri", style = MaterialTheme.typography.headlineMedium)
                Text(cidadao?.email ?: "Cidadão demonstrativo", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            InfoCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Conta do MVP", style = MaterialTheme.typography.titleMedium)
                    Text(if (cidadao == null) "Este perfil é apenas demonstrativo. Cadastre seu nome e e-mail pelo login para salvar um perfil local." else "Seu nome e e-mail estão salvos neste dispositivo. O login continua demonstrativo, sem autenticação real ou conta on-line.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            PrimaryButton("Sair", onSair, Modifier.fillMaxWidth())
        }
    }
}
