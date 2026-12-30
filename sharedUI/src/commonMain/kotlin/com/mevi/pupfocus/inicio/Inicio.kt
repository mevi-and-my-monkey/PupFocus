package com.mevi.pupfocus.inicio

import androidx.compose.runtime.Composable
import com.mevi.pupfocus.avisos.recordarPermisoDeAvisos
import com.mevi.pupfocus.momentos.PantallaAlVolver
import com.mevi.pupfocus.momentos.PantallaDescansoCorto
import com.mevi.pupfocus.momentos.PantallaDescansoLargo
import com.mevi.pupfocus.momentos.PantallaSesionCompleta
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.presentacion.inicio.EstadoAlVolver
import com.mevi.pupfocus.presentacion.inicio.EstadoAntesDeEmpezar
import com.mevi.pupfocus.presentacion.inicio.EstadoConcentracion
import com.mevi.pupfocus.presentacion.inicio.EstadoDescansoCorto
import com.mevi.pupfocus.presentacion.inicio.EstadoDescansoLargo
import com.mevi.pupfocus.presentacion.inicio.EstadoPermisoDeAvisos
import com.mevi.pupfocus.presentacion.inicio.EstadoSesionCompleta
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio

/** Dibuja el momento actual. */
@Composable
fun Inicio(modelo: ModeloInicio, alElegir: (Destino) -> Unit) {
    fun hacer(accion: PresentadorInicio.(Long) -> Unit): () -> Unit = { modelo.hacer(accion) }

    // Sin permiso del teléfono la sesión empieza igual.
    val permiso = recordarPermisoDeAvisos()

    when (val actual = modelo.estado) {
        is EstadoAntesDeEmpezar -> PantallaAntesDeEmpezar(
            estado = actual,
            alElegirActividad = { actividad -> modelo.hacer { elegir(actividad) } },
            alRestar = hacer { restarMinutos() },
            alSumar = hacer { sumarMinutos() },
            alEmpezar = hacer { empezar(it) },
            alElegir = alElegir,
        )
        EstadoPermisoDeAvisos -> PantallaPermisoDeAvisos(
            alAceptar = { permiso.pedir(alResponder = hacer { responderPermiso(quiereAvisos = true, ahora = it) }) },
            alRechazar = hacer { responderPermiso(quiereAvisos = false, ahora = it) },
        )
        is EstadoConcentracion -> PantallaConcentracion(
            estado = actual,
            alReiniciar = hacer { reiniciar(it) },
            alPausarOContinuar = hacer { pausarOContinuar(it) },
            alPausarUnRato = hacer { pausarUnRato(it) },
            alTerminar = hacer { terminar(it) },
            alElegir = alElegir,
        )
        is EstadoSesionCompleta -> PantallaSesionCompleta(
            estado = actual,
            alSeguir = hacer { saltarDescanso(it) },
            alDescansar = hacer { tomarDescanso() },
        )
        is EstadoDescansoCorto -> PantallaDescansoCorto(actual, alSaltar = hacer { saltarDescanso(it) })
        is EstadoDescansoLargo -> PantallaDescansoLargo(
            estado = actual,
            alEmpezarOtro = hacer { saltarDescanso(it) },
            alTerminar = hacer { terminar(it) },
        )
        is EstadoAlVolver -> PantallaAlVolver(
            estado = actual,
            alMarcar = { sesion -> modelo.hacer { marcarODesmarcar(sesion) } },
            alContar = hacer { contarMarcadas() },
        )
    }
}
