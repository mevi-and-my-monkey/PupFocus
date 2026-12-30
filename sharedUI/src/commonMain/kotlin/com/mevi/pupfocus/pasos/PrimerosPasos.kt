package com.mevi.pupfocus.pasos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.cuenta.Acceso
import com.mevi.pupfocus.navegacion.AlRegresar
import com.mevi.pupfocus.navegacion.Modelo
import com.mevi.pupfocus.presentacion.cuenta.ModoDeAcceso
import com.mevi.pupfocus.presentacion.cuenta.PresentadorAcceso
import com.mevi.pupfocus.presentacion.pasos.EstadoPasos
import com.mevi.pupfocus.presentacion.pasos.Paso
import com.mevi.pupfocus.presentacion.pasos.PresentadorPasos

/** Lo que se ve la primera vez que se abre la app. alEntrar avisa que ya hay cuenta, quizá con su avance. */
@Composable
fun PrimerosPasos(modelo: Modelo<PresentadorPasos, EstadoPasos>, acceso: PresentadorAcceso, alEntrar: () -> Unit) {
    var enAcceso by rememberSaveable { mutableStateOf(false) }
    val estado = modelo.estado
    val alSeguir = { modelo.hacer { siguiente() } }
    val alSaltar = { modelo.hacer { saltar() } }

    val alAbrirAcceso = { modo: ModoDeAcceso ->
        acceso.abrir(modo)
        enAcceso = true
    }

    if (enAcceso) {
        Acceso(acceso, alRegresar = { enAcceso = false }, alEntrar = {
            enAcceso = false
            modelo.hacer { alEntrarConCuenta() }
            alEntrar()
        })
        return
    }
    if (estado.paso != Paso.BIENVENIDA) AlRegresar { modelo.hacer { regresar() } }

    when (estado.paso) {
        Paso.BIENVENIDA -> PantallaBienvenida(
            alCrearCuenta = { alAbrirAcceso(ModoDeAcceso.CREAR) },
            alIniciarSesion = { alAbrirAcceso(ModoDeAcceso.ENTRAR) },
            alEmpezar = alSeguir,
        )
        Paso.RAMON -> PasoDeRamon(alSeguir, alSaltar)
        Paso.TIEMPO -> PasoDelTiempo(estado.tramos, estado.explicacionDelTiempo, alSeguir, alSaltar)
        Paso.CASA -> PasoDeLaCasa(estado.casa, estado.nombre, alTerminar = { nombre -> modelo.hacer { listo(nombre) } })
    }
}
