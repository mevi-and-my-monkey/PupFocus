package com.mevi.pupfocus.dominio.premios

data class Racha(val dias: Int, val ultimoDia: Long)

/**
 * dia = número de día local (por ejemplo, LocalDate.toEpochDays()). Se llama al completar una sesión.
 * Si la fecha retrocede un día, como al viajar a otra zona horaria, la racha se queda igual.
 */
fun Racha.conSesion(dia: Long): Racha = when (dia - ultimoDia) {
    -1L, 0L -> this
    1L -> Racha(dias + 1, dia)
    else -> Racha(1, dia)
}

/** Racha que se muestra hoy: si ayer no hubo sesión, es 0. */
fun Racha.visible(hoy: Long): Int = if (hoy - ultimoDia in -1L..1L) dias else 0
