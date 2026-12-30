package com.mevi.pupfocus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.inicio.Inicio
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.PantallaPendiente
import com.mevi.pupfocus.tema.PupFocusTema

@Composable
fun App(dependencias: Dependencias) {
    PupFocusTema {
        var destino by rememberSaveable { mutableStateOf(Destino.INICIO) }
        when (destino) {
            Destino.INICIO -> Inicio(dependencias.inicio, alElegir = { destino = it })
            else -> PantallaPendiente(destino, alElegir = { destino = it })
        }
    }
}
