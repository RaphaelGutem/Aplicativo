package com.example.ajudacidado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import com.example.ajudacidado.ui.*
import com.example.ajudacidado.ui.theme.AjudaCidadãoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val contas = (application as VozCidadaApplication).contas
        val contaVm = ViewModelProvider(this, ContaViewModelFactory(contas.auth))[ContaViewModel::class.java]
        setContent { AjudaCidadãoTheme { AppAutenticado(contaVm, contas::repository) } }
    }
}
