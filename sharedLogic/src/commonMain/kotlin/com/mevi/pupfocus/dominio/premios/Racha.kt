package com.mevi.pupfocus.dominio.premios

data class Racha(val dias: Int, val ultimoDia: Long, val mejor: Int = dias)

fun Racha.conSesion(dia: Long): Racha = when {
    dias == 0 -> con(1, dia)
    dia - ultimoDia in -1L..0L -> this
    dia - ultimoDia == 1L -> con(dias + 1, dia)
    else -> con(1, dia)
}

private fun Racha.con(dias: Int, dia: Long) = Racha(dias, dia, maxOf(mejor, dias))

fun Racha.visible(hoy: Long): Int = if (hoy - ultimoDia in -1L..1L) dias else 0

interface RepositorioDeRacha {
    fun leer(): Racha
    fun guardar(racha: Racha)
}
