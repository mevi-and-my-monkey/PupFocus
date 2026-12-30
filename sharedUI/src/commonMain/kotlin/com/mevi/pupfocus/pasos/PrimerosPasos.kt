package com.mevi.pupfocus.pasos

import androidx.compose.runtime.Composable
import com.mevi.pupfocus.navegacion.AlRegresar
import com.mevi.pupfocus.navegacion.Modelo
import com.mevi.pupfocus.presentacion.pasos.EstadoPasos
import com.mevi.pupfocus.presentacion.pasos.Paso
import com.mevi.pupfocus.presentacion.pasos.PresentadorPasos

/** Lo que se ve la primera vez que se abre la app. */
@Composable
fun PrimerosPasos(modelo: Modelo<PresentadorPasos, EstadoPasos>) {
    val estado = modelo.estado
    val alSeguir = { modelo.hacer { siguiente() } }
    val alSaltar = { modelo.hacer { saltar() } }

    if (estado.paso != Paso.BIENVENIDA) AlRegresar { modelo.hacer { regresar() } }

    when (estado.paso) {
        Paso.BIENVENIDA -> PantallaBienvenida(alEmpezar = alSeguir)
        Paso.RAMON -> PasoDeRamon(alSeguir, alSaltar)
        Paso.TIEMPO -> PasoDelTiempo(estado.tramos, estado.explicacionDelTiempo, alSeguir, alSaltar)
        Paso.CASA -> PasoDeLaCasa(estado.casa, alTerminar = { nombre -> modelo.hacer { listo(nombre) } })
    }
}
