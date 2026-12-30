package com.mevi.pupfocus.dominio.calendario

data class Fecha(val anio: Int, val mes: Int, val dia: Int)

fun diaDeLaSemana(dia: Long): Int = (dia + 3).mod(7)

fun lunesDe(dia: Long): Long = dia - diaDeLaSemana(dia)

fun fechaDe(dia: Long): Fecha {
    val desdeMarzoDel0 = dia + 719_468
    val era = desdeMarzoDel0.floorDiv(DIAS_EN_400_ANIOS)
    val enLaEra = desdeMarzoDel0 - era * DIAS_EN_400_ANIOS
    val anio = (enLaEra - enLaEra / 1_460 + enLaEra / 36_524 - enLaEra / 146_096) / 365
    val enElAnio = enLaEra - (365 * anio + anio / 4 - anio / 100)
    val mes = (5 * enElAnio + 2) / 153
    return Fecha(
        anio = (anio + era * 400 + if (mes >= 10) 1 else 0).toInt(),
        mes = (if (mes < 10) mes + 3 else mes - 9).toInt(),
        dia = (enElAnio - (153 * mes + 2) / 5 + 1).toInt(),
    )
}

private const val DIAS_EN_400_ANIOS = 146_097L
