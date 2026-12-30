package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.presentacion.texto.Tiempo
import com.mevi.pupfocus.presentacion.texto.contar
import com.mevi.pupfocus.presentacion.texto.entreHaciaArriba
import com.mevi.pupfocus.presentacion.texto.tiempoDe

/** alTerminarAntes es el texto de la hoja "¿Terminamos antes?". */
data class EstadoConcentracion(
    val saludo: String,
    val racha: String,
    val tiempo: Tiempo,
    val alTerminarAntes: String,
    val enPausa: Boolean,
) : EstadoInicio

fun estadoConcentracion(
    nombre: String,
    diasDeRacha: Int,
    faltanMs: Long,
    enPausa: Boolean = false,
): EstadoConcentracion {
    val minutos = faltanMs.entreHaciaArriba(MINUTO_MS)
    val teFaltan = if (minutos == 1L) "Te falta" else "Te faltan"
    return EstadoConcentracion(
        saludo = if (nombre.isBlank()) "A concentrarse" else "A concentrarse, ${nombre.trim()}",
        racha = contar(diasDeRacha.toLong(), "día"),
        tiempo = tiempoDe(faltanMs),
        alTerminarAntes = "$teFaltan ${contar(minutos, "minuto")}. Ramón puede esperarte si necesitas una pausa.",
        enPausa = enPausa,
    )
}
