package com.example.ajudacidado.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.R
import com.example.ajudacidado.ui.components.AppTextField
import com.example.ajudacidado.ui.components.BrandLogo
import com.example.ajudacidado.ui.components.PrimaryButton
import com.example.ajudacidado.ui.theme.VozDimens
import com.example.ajudacidado.ui.theme.VozShapes

@Composable
fun TelaLogin(onEntrar: (String, String) -> Unit, onCriarConta: () -> Unit, onEsqueciSenha: () -> Unit,
    ocupado: Boolean = false, habilitado: Boolean = true, rolagem: Boolean = false,
    rotuloEmail: String = "E-mail") {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var senhaVisivel by remember { mutableStateOf(false) }
    var tentouEntrar by remember { mutableStateOf(false) }
    val emailInvalido = tentouEntrar && email.isBlank()
    val senhaInvalida = tentouEntrar && senha.isBlank()

    Column(
        modifier = Modifier.fillMaxSize().then(if (rolagem) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = VozDimens.pageHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(42.dp))
        BrandLogo()
        Spacer(Modifier.height(22.dp))
        Image(
            painter = painterResource(R.drawable.civic_hero_reference),
            contentDescription = "Ilustração cívica",
            modifier = Modifier.fillMaxWidth().height(122.dp).clip(VozShapes.card),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(26.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Entrar", style = MaterialTheme.typography.headlineMedium)
            Text("Acompanhe as solicitações da sua cidade.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(22.dp))
        AppTextField(email, { email = it }, rotuloEmail, Modifier.fillMaxWidth(), leadingIcon = Icons.Default.PersonOutline, isError = emailInvalido)
        if (emailInvalido) Text("Informe seu e-mail ou usuário.", Modifier.fillMaxWidth().padding(top = 4.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(14.dp))
        AppTextField(senha, { senha = it }, "Senha", Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Lock, password = true, passwordVisible = senhaVisivel, onPasswordVisibilityChange = { senhaVisivel = !senhaVisivel }, isError = senhaInvalida)
        if (senhaInvalida) Text("Informe sua senha.", Modifier.fillMaxWidth().padding(top = 4.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        Text("Esqueci minha senha", Modifier.fillMaxWidth().padding(top = 12.dp).clickable(onClick = onEsqueciSenha), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(22.dp))
        PrimaryButton("Entrar", {
            tentouEntrar = true
            if (email.isNotBlank() && senha.isNotBlank()) {
                onEntrar(email, senha)
            }
        }, Modifier.fillMaxWidth(), enabled = habilitado && !ocupado)
        if (rolagem) Spacer(Modifier.height(20.dp)) else Spacer(Modifier.weight(1f))
        Text("Não possui conta? Cadastre-se", Modifier.padding(bottom = 24.dp).clickable(onClick = onCriarConta), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}
