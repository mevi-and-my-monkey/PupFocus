package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import com.mevi.pupfocus.presentacion.texto.duracionDe
import com.mevi.pupfocus.presentacion.texto.enLetras
import com.mevi.pupfocus.presentacion.texto.nombre

/** Ramón pregunta cuáles sesiones sí se hicieron. */
data class EstadoAlVolver(
    val explicacion: String,
    val sesiones: List<SesionPorConfirmar>,
    val boton: String,
) : EstadoInicio

/** inicio y fin en milisegundos; cada teléfono los escribe con su formato de 12 o 24 horas. */
data class SesionPorConfirmar(
    val id: String,
    val actividad: String,
    val inicio: Long,
    val fin: Long,
    val duracion: String,
    val marcada: Boolean,
)

internal fun estadoAlVolver(sesiones: List<SesionHecha>, desmarcadas: Set<String>): EstadoAlVolver {
    val marcadas = sesiones.count { it.id !in desmarcadas }
    return EstadoAlVolver(
        explicacion = "Pasaron ${enLetras(sesiones.size)} sesiones. Marca las que sí hiciste.",
        sesiones = sesiones.map {
            SesionPorConfirmar(
                id = it.id,
                actividad = it.actividad.nombre(),
                inicio = it.inicio,
                fin = it.fin,
                duracion = duracionDe(it.minutos),
                marcada = it.id !in desmarcadas,
            )
        },
        boton = when (marcadas) {
            0 -> "No contar ninguna"
            sesiones.size -> "Contar las ${enLetras(marcadas)}"
            else -> "Contar ${enLetras(marcadas)}"
        },
    )
}
