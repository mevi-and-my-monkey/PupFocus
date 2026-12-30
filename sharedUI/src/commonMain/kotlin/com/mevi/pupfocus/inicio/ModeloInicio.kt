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

/** Une el presentador con Compose. Aquí no hay reglas: solo pide el estado y manda acciones. */
@Stable
class ModeloInicio(private val presentador: PresentadorInicio) {
    var estado: EstadoInicio by mutableStateOf(presentador.estado(horaDelTelefono()))
        private set

    /** Cambia con cada acción, para volver a calcular cuánto falta para el siguiente cambio. */
    internal var acciones by mutableIntStateOf(0)
        private set

    /** Cambia cuando se anota una sesión: es momento de copiarla a la cuenta. */
    var anotadas by mutableIntStateOf(0)
        private set

    /** Cambia con cada sesión y con lo que llega de la cuenta, porque también cambian el rincón y el progreso. */
    var novedades by mutableIntStateOf(0)
        private set

    fun hacer(accion: PresentadorInicio.(Long) -> Unit) {
        val ahora = horaDelTelefono()
        presentador.accion(ahora)
        estado = presentador.estado(ahora)
        acciones++
    }

    /** Cambió lo guardado en el teléfono: todo se vuelve a leer. */
    fun volverALeer() {
        novedades++
        hacer {}
    }

    /** Solo avisa cuándo volver a dibujar: el tiempo siempre sale del reloj. */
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

/** Sigue el reloj en cualquier lugar de la app, para anotar cada sesión aunque Inicio no esté a la vista. */
@Composable
fun recordarInicio(presentador: PresentadorInicio): ModeloInicio {
    val modelo = remember(presentador) { ModeloInicio(presentador) }
    val ciclo = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(modelo, ciclo, modelo.acciones) {
        ciclo.repeatOnLifecycle(Lifecycle.State.STARTED) { modelo.seguirElReloj() }
    }
    return modelo
}
