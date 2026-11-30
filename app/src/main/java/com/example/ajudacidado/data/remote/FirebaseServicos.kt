package com.example.ajudacidado.data.remote

import android.content.Context
import com.example.ajudacidado.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings

class FirebaseServicos(context: Context) {
    val app: FirebaseApp?
    val auth: FirebaseAuth?
    val firestore: FirebaseFirestore?
    init {
        val emulador = BuildConfig.DEBUG && BuildConfig.FIREBASE_EMULATORS
        val configurado = emulador || listOf(BuildConfig.FIREBASE_PROJECT_ID, BuildConfig.FIREBASE_APP_ID, BuildConfig.FIREBASE_API_KEY).all { it.isNotBlank() }
        app = if (!configurado) null else {
            val options = if (emulador) FirebaseOptions.Builder()
                .setProjectId("demo-voz-cidada").setApplicationId("1:1234567890:android:0000000000000000000000")
                .setApiKey("AIzaSy000000000000000000000000000000000").build()
            else FirebaseOptions.Builder().setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                .setApplicationId(BuildConfig.FIREBASE_APP_ID).setApiKey(BuildConfig.FIREBASE_API_KEY).build()
            FirebaseApp.getApps(context).firstOrNull { it.name == "contas" }
                ?: FirebaseApp.initializeApp(context, options, "contas")
        }
        auth = app?.let { FirebaseAuth.getInstance(it).also { a -> if (emulador) a.useEmulator("10.0.2.2", 9099) } }
        firestore = app?.let { FirebaseFirestore.getInstance(it).also { db ->
            db.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
            if (emulador) db.useEmulator("10.0.2.2", 8080)
        } }
    }
}
