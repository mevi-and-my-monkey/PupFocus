package com.mevi.pupfocus.inicio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.presentacion.inicio.EstadoInicio
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio
import kotlinx.coroutines.delay

@Stable
class ModeloInicio(private val presentador: PresentadorInicio) {
    var estado: EstadoInicio by mutableStateOf(presentador.estado(horaDelTelefono()))
        private set

    internal var acciones by mutableIntStateOf(0)
        private set

    var anotadas by mutableIntStateOf(0)
        private set

    var novedades by mutableIntStateOf(0)
        private set

    fun hacer(accion: PresentadorInicio.(Long) -> Unit) {
        val ahora = horaDelTelefono()
        presentador.accion(ahora)
        estado = presentador.estado(ahora)
        acciones++
    }

    fun volverALeer() {
        novedades++
        hacer {}
    }

    internal suspend fun seguirElReloj() {
        while (true) {
            val ahora = horaDelTelefono()
            if (presentador.alPasarElTiempo(ahora)) {
                anotadas++
                novedades++
            }
            estado = presentador.estado(ahora)
            delay(presentador.esperaHastaElCambio(ahora))
        }
    }
}

@Composable
fun recordarInicio(presentador: PresentadorInicio): ModeloInicio {
    val modelo = remember(presentador) { ModeloInicio(presentador) }
    val ciclo = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(modelo, ciclo, modelo.acciones) {
        ciclo.repeatOnLifecycle(Lifecycle.State.STARTED) { modelo.seguirElReloj() }
    }
    return modelo
}
