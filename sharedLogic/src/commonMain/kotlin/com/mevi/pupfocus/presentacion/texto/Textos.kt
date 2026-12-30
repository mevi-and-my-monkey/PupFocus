package com.mevi.pupfocus.presentacion.texto

import com.mevi.pupfocus.dominio.ciclo.Actividad

internal fun contar(cantidad: Long, singular: String, plural: String = "${singular}s"): String =
    if (cantidad == 1L) "1 $singular" else "$cantidad $plural"

private val EN_LETRAS = listOf("una", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho")

/** Para contar sesiones: "dos". */
internal fun enLetras(cantidad: Int): String = EN_LETRAS.getOrNull(cantidad - 1) ?: "$cantidad"

internal fun Actividad.nombre(): String = when (this) {
    Actividad.ESTUDIAR -> "Estudiar"
    Actividad.TRABAJAR -> "Trabajar"
    Actividad.LEER -> "Leer"
}
