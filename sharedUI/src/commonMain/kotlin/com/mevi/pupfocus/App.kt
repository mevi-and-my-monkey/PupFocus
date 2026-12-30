package com.mevi.pupfocus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleStartEffect
import com.mevi.pupfocus.inicio.Inicio
import com.mevi.pupfocus.inicio.recordarInicio
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.PantallaPendiente
import com.mevi.pupfocus.tema.PupFocusTema

/** alVerInicio dice si Inicio está a la vista: ahí el aviso no hace falta, porque la pantalla ya lo cuenta. */
@Composable
fun App(dependencias: Dependencias, alVerInicio: (Boolean) -> Unit = {}) {
    PupFocusTema {
        val inicio = recordarInicio(dependencias.inicio)
        var destino by rememberSaveable { mutableStateOf(Destino.INICIO) }
        LifecycleStartEffect(destino) {
            alVerInicio(destino == Destino.INICIO)
            onStopOrDispose { alVerInicio(false) }
        }
        when (destino) {
            Destino.INICIO -> Inicio(inicio, alElegir = { destino = it })
            else -> PantallaPendiente(destino, alElegir = { destino = it })
        }
    }
}
