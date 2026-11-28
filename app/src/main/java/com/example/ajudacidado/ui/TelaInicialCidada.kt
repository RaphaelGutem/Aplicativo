package com.example.ajudacidado.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaInicialCidada(
    onMinhasDemandas: () -> Unit,
    onCriarDemanda: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Voz Cidadã")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Olá!",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "O que você gostaria de fazer hoje?",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Minhas demandas",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Acompanhe suas solicitações, consulte " +
                                "os status e gerencie suas demandas."
                    )

                    Button(
                        onClick = onMinhasDemandas,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Acessar minhas demandas")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Nova demanda",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Relate um problema da sua comunidade " +
                                "conversando com nossa inteligência artificial."
                    )

                    Button(
                        onClick = onCriarDemanda,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Criar nova demanda")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
