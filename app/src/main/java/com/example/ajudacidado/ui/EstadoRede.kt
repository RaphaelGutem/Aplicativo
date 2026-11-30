package com.example.ajudacidado.ui

import android.net.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable fun redeDisponivel(): Boolean {
    val contexto = LocalContext.current
    val manager = remember(contexto) { contexto.getSystemService(ConnectivityManager::class.java) }
    fun conectado() = manager.getNetworkCapabilities(manager.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    var disponivel by remember { mutableStateOf(conectado()) }
    DisposableEffect(manager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { disponivel = conectado() }
            override fun onLost(network: Network) { disponivel = conectado() }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { disponivel = conectado() }
        }
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }
    return disponivel
}
