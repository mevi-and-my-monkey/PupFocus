package com.mevi.pupfocus.dominio.ajustes

import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.planCiclo

/** Minutos de cada tramo y sesiones por ciclo. avisos es null mientras no se le ha preguntado a la persona. */
data class Ajustes(
    val foco: Int = 25,
    val corto: Int = 5,
    val largo: Int = 15,
    val ciclo: Int = 4,
    val avisos: Boolean? = null,
)

private const val PASO_DE_FOCO = 5
private val MINUTOS_DE_FOCO = 5..90

fun Ajustes.puedeSumarFoco(): Boolean = foco < MINUTOS_DE_FOCO.last
fun Ajustes.puedeRestarFoco(): Boolean = foco > MINUTOS_DE_FOCO.first
fun Ajustes.sumarFoco(): Ajustes = conFoco(foco + PASO_DE_FOCO)
fun Ajustes.restarFoco(): Ajustes = conFoco(foco - PASO_DE_FOCO)

private fun Ajustes.conFoco(minutos: Int): Ajustes = copy(foco = minutos.coerceIn(MINUTOS_DE_FOCO))

fun Ajustes.planDesde(ahora: Long): List<Tramo> = planCiclo(ahora, foco, corto, largo, ciclo)

interface RepositorioDeAjustes {
    fun leer(): Ajustes
    fun guardar(ajustes: Ajustes)
}
