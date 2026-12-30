package com.mevi.pupfocus.cuenta

import androidx.compose.runtime.Composable
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.navegacion.AlRegresar
import com.mevi.pupfocus.navegacion.recordarModelo
import com.mevi.pupfocus.presentacion.cuenta.PresentadorAcceso

/** Crear cuenta e Iniciar sesión. Quien la abre le dice antes al presentador cuál de las dos mostrar. */
@Composable
fun Acceso(presentador: PresentadorAcceso, alRegresar: () -> Unit, alEntrar: () -> Unit) {
    val modelo = recordarModelo(presentador, novedades = 0) { estado() }
    val alTerminar = { entro: Boolean ->
        modelo.refrescar()
        if (entro) alEntrar()
    }
    AlRegresar(alRegresar)
    PantallaAcceso(
        estado = modelo.estado,
        alMandar = { correo, contrasena, repetida ->
            modelo.hacer { mandar(correo, contrasena, repetida, horaDelTelefono(), alTerminar) }
        },
        alEntrarCon = { opcion -> modelo.hacer { entrarCon(opcion, horaDelTelefono(), alTerminar) } },
        alOlvidar = { correo -> modelo.hacer { recuperarContrasena(correo) { modelo.refrescar() } } },
        alCambiarDeModo = { modelo.hacer { cambiarDeModo() } },
    )
}
