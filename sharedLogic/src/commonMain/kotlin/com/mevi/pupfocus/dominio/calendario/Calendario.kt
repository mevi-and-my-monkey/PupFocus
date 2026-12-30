package com.mevi.pupfocus.dominio.calendario

/** Dice en qué día cae una hora, según la zona del teléfono. */
fun interface Calendario {
    /** Número de día local, contado desde el 1 de enero de 1970. */
    fun diaDe(momento: Long): Long
}
