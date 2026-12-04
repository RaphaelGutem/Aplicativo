package com.example.ajudacidado

import android.app.Application
import com.example.ajudacidado.data.worker.AgendadorLimpeza

class VozCidadaApplication : Application() {
    lateinit var contas: com.example.ajudacidado.data.ContasContainer
        private set
    override fun onCreate() {
        super.onCreate()
        contas = com.example.ajudacidado.data.ContasContainer(this)
        AgendadorLimpeza.agendar(this)
    }
}
