package com.mevi.pupfocus.rincon

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.navegacion.AlRegresar
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.Modelo
import com.mevi.pupfocus.navegacion.recordarModelo
import com.mevi.pupfocus.presentacion.rincon.EstadoRopa
import com.mevi.pupfocus.presentacion.rincon.PresentadorRincon
import com.mevi.pupfocus.presentacion.rincon.PresentadorRopa

/** Los lugares de la casa y, desde la sala, la ropa. */
@Composable
fun Rincon(
    presentador: PresentadorRincon,
    ropa: Modelo<PresentadorRopa, EstadoRopa>,
    novedades: Int,
    alElegir: (Destino) -> Unit,
) {
    val rincon = recordarModelo(presentador, novedades) { estado() }
    var vistiendo by rememberSaveable { mutableStateOf(false) }
    if (vistiendo) {
        val regresar = { vistiendo = false }
        AlRegresar(regresar)
        PantallaRopa(
            estado = ropa.estado,
            alTocar = { prenda -> ropa.hacer { ponerOQuitar(prenda) } },
            alRegresar = regresar,
            alElegir = { if (it == Destino.RINCON) regresar() else alElegir(it) },
        )
    } else {
        PantallaRincon(
            estado = rincon.estado,
            alTocar = { objeto -> rincon.hacer { ponerOQuitar(objeto) } },
            alIrAlAnterior = { rincon.hacer { irAlAnterior() } },
            alIrAlSiguiente = { rincon.hacer { irAlSiguiente() } },
            alVestir = { vistiendo = true },
            alElegir = alElegir,
        )
    }
}
