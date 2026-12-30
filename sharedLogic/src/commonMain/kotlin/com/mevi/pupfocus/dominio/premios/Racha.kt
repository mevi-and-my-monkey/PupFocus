package com.mevi.pupfocus.dominio.premios

/** mejor es la más larga que se ha tenido: con ella se gana la ropa, que no se pierde al romper la racha. */
data class Racha(val dias: Int, val ultimoDia: Long, val mejor: Int = dias)

/**
 * dia = número de día local (por ejemplo, LocalDate.toEpochDays()). Se llama al completar una sesión.
 * Si la fecha retrocede un día, como al viajar a otra zona horaria, la racha se queda igual.
 */
fun Racha.conSesion(dia: Long): Racha = when {
    dias == 0 -> con(1, dia)
    dia - ultimoDia in -1L..0L -> this
    dia - ultimoDia == 1L -> con(dias + 1, dia)
    else -> con(1, dia)
}

private fun Racha.con(dias: Int, dia: Long) = Racha(dias, dia, maxOf(mejor, dias))

/** Racha que se muestra hoy: si ayer no hubo sesión, es 0. */
fun Racha.visible(hoy: Long): Int = if (hoy - ultimoDia in -1L..1L) dias else 0

interface RepositorioDeRacha {
    fun leer(): Racha
    fun guardar(racha: Racha)
}
