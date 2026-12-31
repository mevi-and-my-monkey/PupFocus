package com.mevi.pupfocus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mevi.pupfocus.datos.horaDelTelefono

class MainActivity : ComponentActivity() {
    private val app get() = application as PupFocusApp

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App(app.dependencias, alVerInicio = { app.inicioALaVista = it }) }
    }

    override fun onStart() {
        super.onStart()
        app.dependencias.inicio.alAbrirLaApp(horaDelTelefono())
    }
}
