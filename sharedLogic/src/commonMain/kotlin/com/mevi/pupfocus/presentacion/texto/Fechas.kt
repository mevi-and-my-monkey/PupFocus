package com.mevi.pupfocus.presentacion.texto

import com.mevi.pupfocus.dominio.calendario.diaDeLaSemana
import com.mevi.pupfocus.dominio.calendario.fechaDe

/** De lunes a domingo. */
internal val DIAS = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
internal val LETRAS_DE_LOS_DIAS = listOf("L", "M", "X", "J", "V", "S", "D")
private val MESES = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
)

/** "Sábado" si fue en los últimos 7 días; si no, "14 de marzo", con el año cuando es otro. */
internal fun nombreDelDia(dia: Long, hoy: Long): String {
    if (hoy - dia in 0L..6L) return DIAS[diaDeLaSemana(dia)]
    val fecha = fechaDe(dia)
    val sinAnio = "${fecha.dia} de ${MESES[fecha.mes - 1]}"
    return if (fecha.anio == fechaDe(hoy).anio) sinAnio else "$sinAnio de ${fecha.anio}"
}
