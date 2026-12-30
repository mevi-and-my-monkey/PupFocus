package com.mevi.pupfocus.progreso

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.navegacion.AlRegresar
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.recordarModelo
import com.mevi.pupfocus.presentacion.progreso.PresentadorHistorial
import com.mevi.pupfocus.presentacion.progreso.PresentadorProgreso
import com.mevi.pupfocus.presentacion.progreso.ProgresoConSesiones
import com.mevi.pupfocus.presentacion.progreso.ProgresoVacio

/** La semana, los retratos y, desde ahí, el historial. */
@Composable
fun Progreso(
    presentador: PresentadorProgreso,
    presentadorDelHistorial: PresentadorHistorial,
    novedades: Int,
    alElegir: (Destino) -> Unit,
) {
    var enHistorial by rememberSaveable { mutableStateOf(false) }
    if (enHistorial) {
        val historial = recordarModelo(presentadorDelHistorial, novedades) { estado(it) }
        val regresar = { enHistorial = false }
        AlRegresar(regresar)
        PantallaHistorial(
            estado = historial.estado,
            alFiltrar = { actividad -> historial.hacer { filtrar(actividad) } },
            alRegresar = regresar,
            alElegir = { if (it == Destino.PROGRESO) regresar() else alElegir(it) },
        )
        return
    }
    val progreso = recordarModelo(presentador, novedades) { estado(it) }
    when (val actual = progreso.estado) {
        ProgresoVacio -> PantallaProgresoVacio(alEmpezar = { alElegir(Destino.INICIO) }, alElegir)
        is ProgresoConSesiones -> PantallaProgreso(actual, alVerHistorial = { enHistorial = true }, alElegir)
    }
}
