package com.mevi.pupfocus.ajustes

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mevi.pupfocus.avisos.PermisoDeAvisos
import com.mevi.pupfocus.avisos.recordarPermisoDeAvisos
import com.mevi.pupfocus.cuenta.Acceso
import com.mevi.pupfocus.cuenta.Cuenta
import com.mevi.pupfocus.cuenta.ModeloCuenta
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.Modelo
import com.mevi.pupfocus.navegacion.recordarModelo
import com.mevi.pupfocus.presentacion.ajustes.EstadoAjustes
import com.mevi.pupfocus.presentacion.ajustes.PresentadorAjustes
import com.mevi.pupfocus.presentacion.cuenta.ConCuenta
import com.mevi.pupfocus.presentacion.cuenta.EstadoCuenta
import com.mevi.pupfocus.presentacion.cuenta.ModoDeAcceso
import com.mevi.pupfocus.presentacion.cuenta.PresentadorAcceso

typealias ModeloAjustes = Modelo<PresentadorAjustes, EstadoAjustes>

/** El modo noche cambia toda la app: por eso este modelo vive arriba de las pantallas. */
@Composable
fun recordarAjustes(presentador: PresentadorAjustes, novedades: Int): ModeloAjustes {
    val permiso: PermisoDeAvisos = recordarPermisoDeAvisos()
    val telefonoDeNoche = isSystemInDarkTheme()
    return recordarModelo(presentador, novedades) { estado(permiso.concedido, telefonoDeNoche) }
}

/** Lo que se puede abrir desde Ajustes. */
private enum class Dentro { AJUSTES, ACCESO, CUENTA }

/**
 * alCambiar avisa a Inicio, que muestra los minutos y las sesiones.
 * alCambiarTodo avisa que cambió lo guardado en el teléfono, y alBorrar, que quizá se borró.
 */
@Composable
fun Ajustes(
    modelo: ModeloAjustes,
    cuenta: ModeloCuenta,
    acceso: PresentadorAcceso,
    alCambiar: () -> Unit,
    alCambiarTodo: () -> Unit,
    alBorrar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    var dentro by rememberSaveable { mutableStateOf(Dentro.AJUSTES) }
    val alRegresar = { dentro = Dentro.AJUSTES }
    val estado = cuenta.estado
    when {
        dentro == Dentro.ACCESO -> Acceso(acceso, alRegresar, alEntrar = {
            dentro = Dentro.CUENTA
            alCambiarTodo()
        })
        dentro == Dentro.CUENTA && estado is ConCuenta ->
            Cuenta(cuenta, estado, alCambiarTodo, alRegresar, alBorrar, alElegir)
        else -> AjustesDelTelefono(
            modelo, estado, alCambiar, alElegir,
            alVerCuenta = {
                if (estado is ConCuenta) {
                    dentro = Dentro.CUENTA
                } else {
                    acceso.abrir(ModoDeAcceso.CREAR)
                    dentro = Dentro.ACCESO
                }
            },
        )
    }
}

@Composable
private fun AjustesDelTelefono(
    modelo: ModeloAjustes,
    cuenta: EstadoCuenta,
    alCambiar: () -> Unit,
    alElegir: (Destino) -> Unit,
    alVerCuenta: () -> Unit,
) {
    val permiso = recordarPermisoDeAvisos()
    val telefonoDeNoche = isSystemInDarkTheme()

    fun hacer(accion: PresentadorAjustes.() -> Unit) {
        modelo.hacer(accion)
        alCambiar()
    }

    PantallaAjustes(
        estado = modelo.estado,
        cuenta = cuenta,
        alVerCuenta = alVerCuenta,
        alRestar = { hacer { restar(it) } },
        alSumar = { hacer { sumar(it) } },
        alEmpezarSolo = { hacer { empezarSolo(it) } },
        alLadrar = { hacer { ladrar(it, horaDelTelefono()) } },
        alAvisar = { prendido ->
            val guardar = { hacer { avisar(prendido, horaDelTelefono()) } }
            if (prendido) permiso.activar(alResponder = guardar) else guardar()
        },
        alPonerModoNoche = { hacer { ponerModoNoche(it, telefonoDeNoche) } },
        alElegir = alElegir,
    )
}
