
package com.example.ajudacidado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.ajudacidado.data.local.DatabaseProvider
import com.example.ajudacidado.data.repository.DemandaRepositoryImpl
import com.example.ajudacidado.domain.model.Demanda
import com.example.ajudacidado.domain.model.Prioridade
import com.example.ajudacidado.domain.model.StatusDemanda
import com.example.ajudacidado.ui.DemandaViewModel
import com.example.ajudacidado.ui.DemandaViewModelFactory
import com.example.ajudacidado.ui.TelaCadastroDemanda
import com.example.ajudacidado.ui.TelaDetalheDemanda
import com.example.ajudacidado.ui.TelaInicialCidada
import com.example.ajudacidado.ui.TelaListaDemandas
import com.example.ajudacidado.ui.TelaLogin
import com.example.ajudacidado.ui.TelaPerfil
import com.example.ajudacidado.ui.TelaRedefinirSenha
import com.example.ajudacidado.ui.components.AppBottomBar
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme
import java.util.UUID

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(this)

        val repository = DemandaRepositoryImpl(
            database.demandaDao()
        )

        val factory = DemandaViewModelFactory(repository)

        val viewModel = ViewModelProvider(
            this,
            factory
        )[DemandaViewModel::class.java]

        setContent {
            AjudaCidadãoTheme {
                AppVozCidada(viewModel)
            }
        }
    }
}

@Composable
fun AppVozCidada(viewModel: DemandaViewModel) {

    // 0 = Login
    // 1 = Home
    // 2 = Minhas demandas
    // 3 = Detalhes
    // 4 = Cadastro de demanda
    // 5 = Cadastro de conta (temporário)
    // 6 = Redefinição de senha demonstrativa
    // 7 = Perfil demonstrativo

    var telaAtual by remember {
        mutableIntStateOf(0)
    }

    var demandas by remember {
        mutableStateOf<List<Demanda>>(emptyList())
    }

    var demandaSelecionada by remember {
        mutableStateOf<Demanda?>(null)
    }

    // Tratamento do botão voltar do Android
    BackHandler(enabled = telaAtual != 0) {
        when (telaAtual) {
            1 -> telaAtual = 0 // Home -> Login
            2 -> telaAtual = 1 // Demandas -> Home
            3 -> telaAtual = 2 // Detalhes -> Demandas
            4 -> telaAtual = 1 // Cadastro de demanda -> Home
            5, 6 -> telaAtual = 0 // Cadastro/recuperação -> Login
            7 -> telaAtual = 1 // Perfil -> Home
        }
    }

    LaunchedEffect(telaAtual) {
        if (telaAtual == 1 || telaAtual == 2) {
            viewModel.listarDemandas { resultado ->
                demandas = resultado
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (telaAtual in listOf(1, 2, 3, 4, 7)) {
                AppBottomBar(
                    selected = when (telaAtual) {
                        1 -> 0
                        4 -> 1
                        2, 3 -> 2
                        else -> 3
                    },
                    onSelect = { novaTela ->
                        demandaSelecionada = null
                        telaAtual = when (novaTela) {
                            0 -> 1
                            1 -> 4
                            2 -> 2
                            else -> 7
                        }
                    }
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when (telaAtual) {

                // LOGIN
                0 -> {
                    TelaLogin(
                        onEntrar = {
                            telaAtual = 1
                        },
                        onCriarConta = {
                            telaAtual = 5
                        },
                        onEsqueciSenha = {
                            telaAtual = 6
                        }
                    )
                }

                // HOME
                1 -> {
                    TelaInicialCidada(
                        onMinhasDemandas = {
                            telaAtual = 2
                        },
                        onCriarDemanda = {
                            telaAtual = 4
                        },
                        demandasRecentes = demandas,
                        onAcompanhar = { telaAtual = 2 },
                        onPerfil = { telaAtual = 7 }
                    )
                }

                // MINHAS DEMANDAS
                2 -> {
                    TelaListaDemandas(
                        demandas = demandas,
                        onVoltar = { telaAtual = 1 },
                        onSelecionarDemanda = { demanda ->
                            demandaSelecionada = demanda
                            telaAtual = 3
                        }
                    )
                }

                // DETALHES
                3 -> {
                    demandaSelecionada?.let { demanda ->
                        TelaDetalheDemanda(
                            demanda = demanda,
                            onVoltar = {
                                telaAtual = 2
                            }
                        )
                    }
                }

                // CADASTRO DE DEMANDA TEMPORÁRIO
                4 -> {
                    TelaCadastroDemanda(
                        onVoltar = { telaAtual = 1 },
                        onSalvar = {
                                titulo, descricao, categoria, localizacao, onResultado ->

                            val demanda = Demanda(
                                id = UUID.randomUUID().toString(),
                                titulo = titulo,
                                descricao = descricao,
                                categoria = categoria,
                                prioridade = Prioridade.MEDIA,
                                status = StatusDemanda.RECEBIDA,
                                localizacao = localizacao.ifBlank { null },
                                dataCriacao = System.currentTimeMillis()
                            )

                            viewModel.registrarDemanda(demanda) { sucesso ->
                                onResultado(sucesso)

                                if (sucesso) {
                                    telaAtual = 2
                                }
                            }
                        }
                    )
                }

                // CADASTRO DE CONTA - PLACEHOLDER
                5 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Cadastro de conta")
                        Text("Esta funcionalidade será implementada posteriormente.")

                        Button(
                            onClick = {
                                telaAtual = 0
                            }
                        ) {
                            Text("Voltar ao login")
                        }
                    }
                }

                // REDEFINIÇÃO DE SENHA DEMONSTRATIVA
                6 -> {
                    TelaRedefinirSenha(onVoltar = { telaAtual = 0 })
                }

                // PERFIL DEMONSTRATIVO
                7 -> {
                    TelaPerfil(onSair = { telaAtual = 0 })
                }
            }
        }
    }
}
