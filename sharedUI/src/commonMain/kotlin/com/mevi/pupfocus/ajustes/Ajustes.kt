package com.mevi.pupfocus.ajustes

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.mevi.pupfocus.avisos.PermisoDeAvisos
import com.mevi.pupfocus.avisos.recordarPermisoDeAvisos
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.Modelo
import com.mevi.pupfocus.navegacion.recordarModelo
import com.mevi.pupfocus.presentacion.ajustes.EstadoAjustes
import com.mevi.pupfocus.presentacion.ajustes.PresentadorAjustes

typealias ModeloAjustes = Modelo<PresentadorAjustes, EstadoAjustes>

/** El modo noche cambia toda la app: por eso este modelo vive arriba de las pantallas. */
@Composable
fun recordarAjustes(presentador: PresentadorAjustes, novedades: Int): ModeloAjustes {
    val permiso: PermisoDeAvisos = recordarPermisoDeAvisos()
    val telefonoDeNoche = isSystemInDarkTheme()
    return recordarModelo(presentador, novedades) { estado(permiso.concedido, telefonoDeNoche) }
}

/** alCambiar avisa a Inicio, que muestra los minutos y las sesiones. */
@Composable
fun Ajustes(modelo: ModeloAjustes, alCambiar: () -> Unit, alElegir: (Destino) -> Unit) {
    val permiso = recordarPermisoDeAvisos()
    val telefonoDeNoche = isSystemInDarkTheme()

    fun hacer(accion: PresentadorAjustes.() -> Unit) {
        modelo.hacer(accion)
        alCambiar()
    }

    PantallaAjustes(
        estado = modelo.estado,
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
