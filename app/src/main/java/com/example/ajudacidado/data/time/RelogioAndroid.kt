package com.example.ajudacidado.data.time

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.example.ajudacidado.domain.model.Instante
import com.example.ajudacidado.domain.model.Relogio

class RelogioAndroid(context: Context) : Relogio {
    private val resolver = context.applicationContext.contentResolver

    override fun agora(): Instante {
        val boot = try {
            Settings.Global.getInt(resolver, Settings.Global.BOOT_COUNT, -1).takeIf { it >= 0 }
        } catch (_: SecurityException) { null }
        return Instante(System.currentTimeMillis(), SystemClock.elapsedRealtime(), boot)
    }
}
