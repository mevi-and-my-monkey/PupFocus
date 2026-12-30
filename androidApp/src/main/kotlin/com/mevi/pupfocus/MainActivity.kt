package com.mevi.pupfocus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mevi.pupfocus.datos.horaDelTelefono

class MainActivity : ComponentActivity() {
    private val dependencias by lazy { (application as PupFocusApp).dependencias }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App(dependencias) }
    }

    override fun onStart() {
        super.onStart()
        dependencias.inicio.alAbrirLaApp(horaDelTelefono())
    }
}
