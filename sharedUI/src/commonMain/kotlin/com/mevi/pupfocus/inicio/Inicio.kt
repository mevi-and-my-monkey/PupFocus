package com.mevi.pupfocus.inicio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.presentacion.inicio.EstadoAntesDeEmpezar
import com.mevi.pupfocus.presentacion.inicio.EstadoConcentracion
import com.mevi.pupfocus.presentacion.inicio.EstadoPermisoDeAvisos
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio
import kotlinx.coroutines.delay

/** Une el presentador con las pantallas de Inicio. */
@Composable
fun Inicio(presentador: PresentadorInicio, alElegir: (Destino) -> Unit) {
    var estado by remember(presentador) { mutableStateOf(presentador.estado(horaDelTelefono())) }
    // Cada acción crea un número nuevo, que vuelve a calcular cuánto falta para el siguiente cambio.
    var acciones by remember { mutableStateOf(0) }

    fun hacer(accion: PresentadorInicio.(Long) -> Unit): () -> Unit = {
        val ahora = horaDelTelefono()
        presentador.accion(ahora)
        estado = presentador.estado(ahora)
        acciones++
    }

    // Solo avisa cuándo volver a dibujar: el tiempo siempre sale del reloj. Al regresar a la app se repite.
    val ciclo = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(presentador, ciclo, acciones) {
        ciclo.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val ahora = horaDelTelefono()
                estado = presentador.estado(ahora)
                delay(presentador.esperaHastaElCambio(ahora))
            }
        }
    }

    // Sin permiso del teléfono la sesión empieza igual.
    val pedirPermiso = pedirPermisoDeAvisos(alResponder = hacer { responderPermiso(quiereAvisos = true, ahora = it) })

    when (val actual = estado) {
        is EstadoAntesDeEmpezar -> PantallaAntesDeEmpezar(
            estado = actual,
            alElegirActividad = { actividad -> hacer { elegir(actividad) }() },
            alRestar = hacer { restarMinutos() },
            alSumar = hacer { sumarMinutos() },
            alEmpezar = hacer { empezar(it) },
            alElegir = alElegir,
        )
        EstadoPermisoDeAvisos -> PantallaPermisoDeAvisos(
            alAceptar = pedirPermiso,
            alRechazar = hacer { responderPermiso(quiereAvisos = false, ahora = it) },
        )
        is EstadoConcentracion -> PantallaConcentracion(
            estado = actual,
            alReiniciar = hacer { reiniciar(it) },
            alPausarOContinuar = hacer { pausarOContinuar(it) },
            alSaltar = hacer { saltar(it) },
            alElegir = alElegir,
        )
    }
}
