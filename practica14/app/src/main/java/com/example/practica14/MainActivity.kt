package com.example.practica14

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ctx = applicationContext
        org.osmdroid.config.Configuration.getInstance().load(
            ctx,
            ctx.getSharedPreferences(
                "osmdroid",
                0
            )
        )
        // Asignamos una firma única, eliminamos cualquier rastro de "com.exaple"
        org.osmdroid.config.Configuration.getInstance().userAgentValue = "practica14_MeriR_w/1.0"
        setContent {
            MapaOSMScreen()
        }
    }
}