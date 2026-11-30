package com.example.ajudacidado

import android.app.Application
import com.example.ajudacidado.data.worker.AgendadorLimpeza

class VozCidadaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AgendadorLimpeza.agendar(this)
    }
}
