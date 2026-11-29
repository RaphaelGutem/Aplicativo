
package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ajudacidado.ui.design.VozCidadaPrimaryButton
import com.example.ajudacidado.ui.design.VozCidadaSpacing

@Composable
fun TelaLogin(
    onEntrar: () -> Unit,
    onCriarConta: () -> Unit,
    onEsqueciSenha: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

    var erroEmail by remember { mutableStateOf(false) }
    var erroSenha by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(VozCidadaSpacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Voz Cidadã",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Entre na sua conta",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                erroEmail = it.isBlank()
            },
            label = { Text("E-mail ou usuário") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = erroEmail
        )

        if (erroEmail) {
            Text(
                text = "Informe seu e-mail ou usuário.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = {
                senha = it
                erroSenha = it.isBlank()
            },
            label = { Text("Senha") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = erroSenha
        )

        if (erroSenha) {
            Text(
                text = "Informe sua senha.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onEsqueciSenha,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Esqueci minha senha")
        }

        Spacer(modifier = Modifier.height(16.dp))

        VozCidadaPrimaryButton(
            text = "Entrar",
            onClick = {
                erroEmail = email.isBlank()
                erroSenha = senha.isBlank()

                if (email.isNotBlank() && senha.isNotBlank()) {
                    onEntrar()
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onCriarConta
        ) {
            Text("Não possui conta? Cadastre-se")
        }
    }
}
