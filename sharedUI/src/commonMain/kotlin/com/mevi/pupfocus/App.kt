package com.mevi.pupfocus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.concentracion.PantallaConcentracion
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.PantallaPendiente
import com.mevi.pupfocus.presentacion.concentracion.ejemploConcentracion
import com.mevi.pupfocus.tema.PupFocusTema

@Composable
fun App() {
    PupFocusTema {
        var destino by rememberSaveable { mutableStateOf(Destino.INICIO) }
        when (destino) {
            // Los botones cobran vida en la fase 2, junto con el ciclo.
            Destino.INICIO -> PantallaConcentracion(
                estado = remember { ejemploConcentracion() },
                alReiniciar = {},
                alPausar = {},
                alSaltar = {},
                alElegir = { destino = it },
            )
            else -> PantallaPendiente(destino, alElegir = { destino = it })
        }
    }
}
