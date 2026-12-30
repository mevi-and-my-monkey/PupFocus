package com.mevi.pupfocus.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleStartEffect
import com.mevi.pupfocus.datos.horaDelTelefono

/** Une un presentador con Compose: pide su estado y le manda acciones. */
@Stable
class Modelo<P, E>(private val presentador: P, private val leer: P.(Long) -> E) {
    var estado: E by mutableStateOf(presentador.leer(horaDelTelefono()))
        private set

    fun hacer(accion: P.() -> Unit) {
        presentador.accion()
        refrescar()
    }

    internal fun refrescar() {
        estado = presentador.leer(horaDelTelefono())
    }
}

/** Se vuelve a leer al abrir la app, que puede ser otro día, y cuando cambia novedades. */
@Composable
fun <P, E> recordarModelo(presentador: P, novedades: Int, leer: P.(Long) -> E): Modelo<P, E> {
    val modelo = remember(presentador) { Modelo(presentador, leer) }
    LifecycleStartEffect(modelo, novedades) {
        modelo.refrescar()
        onStopOrDispose {}
    }
    return modelo
}
