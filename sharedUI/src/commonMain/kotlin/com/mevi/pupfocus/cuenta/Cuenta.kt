package com.mevi.pupfocus.cuenta

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.navegacion.AlRegresar
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.Modelo
import com.mevi.pupfocus.presentacion.cuenta.ConCuenta
import com.mevi.pupfocus.presentacion.cuenta.EstadoCuenta
import com.mevi.pupfocus.presentacion.cuenta.PresentadorCuenta

typealias ModeloCuenta = Modelo<PresentadorCuenta, EstadoCuenta>

/** alCambiar avisa que cambió lo guardado en el teléfono: hay que volver a leer toda la app. */
@Composable
fun Cuenta(
    modelo: ModeloCuenta,
    estado: ConCuenta,
    alCambiar: () -> Unit,
    alRegresar: () -> Unit,
    alBorrar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    var confirmando by rememberSaveable { mutableStateOf(false) }
    val guardar = { modelo.hacer { guardarCopia(horaDelTelefono(), alCambiar) } }

    LaunchedEffect(modelo) { guardar() }
    AlRegresar(alRegresar)
    PantallaCuenta(
        estado = estado,
        alReintentar = guardar,
        alCerrarSesion = { modelo.hacer { cerrarSesion() } },
        alPedirBorrar = { confirmando = true },
        alElegir = { if (it == Destino.AJUSTES) alRegresar() else alElegir(it) },
    )
    if (confirmando) {
        HojaBorrarCuenta(
            alConservar = { confirmando = false },
            alBorrar = {
                confirmando = false
                modelo.hacer { borrar(horaDelTelefono(), alBorrar) }
            },
        )
    }
}
