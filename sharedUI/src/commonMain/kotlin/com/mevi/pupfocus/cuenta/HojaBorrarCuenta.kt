package com.mevi.pupfocus.cuenta

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mevi.pupfocus.componentes.BotonDeOrilla
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.HojaDePregunta
import com.mevi.pupfocus.tema.Tema

/** Tocar afuera es igual a "Conservar mi cuenta". */
@Composable
fun HojaBorrarCuenta(alConservar: () -> Unit, alBorrar: () -> Unit) = HojaDePregunta(
    pregunta = "¿Borrar tu cuenta?",
    explicacion = "Se borran tu racha, tus horas y todo lo que ganó Ramón. No se puede recuperar.",
    alCerrar = alConservar,
) {
    BotonPrincipal("Conservar mi cuenta", alConservar, fondo = Tema.colores.accion, letra = Color.White)
    BotonDeOrilla("Borrar para siempre", alBorrar, color = Tema.colores.alerta)
}
