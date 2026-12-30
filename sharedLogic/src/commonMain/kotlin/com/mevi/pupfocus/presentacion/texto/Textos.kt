package com.mevi.pupfocus.presentacion.texto

internal fun contar(cantidad: Long, singular: String, plural: String = "${singular}s"): String =
    if (cantidad == 1L) "1 $singular" else "$cantidad $plural"
