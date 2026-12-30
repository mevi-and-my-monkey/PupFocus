package com.mevi.pupfocus.tema

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mevi.pupfocus.dominio.ciclo.Actividad

/** Los libros de la repisa, de lunes a domingo, y las marcas del historial. */
object ColoresDeLibros {
    val Repisa = Color(0xFF794626)

    // El diseño no muestra ningún domingo con tiempo: lleva el color del lunes.
    private val dia = listOf(0xFFA3394B, 0xFF1F4D45, 0xFFD9772F, 0xFF2B4A78, 0xFF7A5230, 0xFF607F5B, 0xFFA3394B).map(::Color)
    private val noche = listOf(0xFFEB536C, 0xFF2D7264, 0xFFFEAC42, 0xFF406BAE, 0xFFB17645, 0xFF89B783, 0xFFEB536C).map(::Color)

    val semana: List<Color> @Composable get() = if (Tema.deNoche) noche else dia

    @Composable
    fun de(actividad: Actividad): Color = when (actividad) {
        Actividad.LEER -> semana[0]
        Actividad.TRABAJAR -> semana[2]
        Actividad.ESTUDIAR -> if (Tema.deNoche) Color(0xFF43A993) else Color(0xFF2F7566)
    }
}
