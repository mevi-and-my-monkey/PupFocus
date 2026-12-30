package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.escena.Escena
import com.mevi.pupfocus.presentacion.texto.Tiempo
import com.mevi.pupfocus.presentacion.texto.contar
import com.mevi.pupfocus.presentacion.texto.entreHaciaArriba
import com.mevi.pupfocus.presentacion.texto.tiempoDe

/**
 * sesion dice en cuál va y si está en pausa. sigueEn solo viene en la pausa que termina sola.
 * alTerminarAntes es el texto de la hoja "¿Terminamos antes?".
 */
data class EstadoConcentracion(
    val saludo: String,
    val racha: String,
    val tiempo: Tiempo,
    val sesion: String,
    val sigueEn: Tiempo?,
    val alTerminarAntes: String,
    val enPausa: Boolean,
    val escena: Escena,
) : EstadoInicio

fun estadoConcentracion(
    nombre: String,
    diasDeRacha: Int,
    faltanMs: Long,
    sesion: String,
    enPausa: Boolean = false,
    sigueEn: Tiempo? = null,
    escena: Escena = Escena(),
): EstadoConcentracion {
    val minutos = faltanMs.entreHaciaArriba(MINUTO_MS)
    val teFaltan = if (minutos == 1L) "Te falta" else "Te faltan"
    return EstadoConcentracion(
        saludo = if (nombre.isBlank()) "A concentrarse" else "A concentrarse, ${nombre.trim()}",
        racha = contar(diasDeRacha.toLong(), "día"),
        tiempo = tiempoDe(faltanMs),
        sesion = sesion,
        sigueEn = sigueEn,
        alTerminarAntes = "$teFaltan ${contar(minutos, "minuto")}. Ramón puede esperarte si necesitas una pausa.",
        enPausa = enPausa,
        escena = escena,
    )
}
