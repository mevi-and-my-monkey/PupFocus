package com.mevi.pupfocus.dominio.premios

/** Cada retrato recuerda algo que ya se logró; ninguno se pierde. Los que tienen prenda llegan junto con ella. */
enum class Retrato(val prenda: Prenda? = null) {
    GORRO(Prenda.GORRO),
    CORBATA(Prenda.CORBATA),
    /** Con la primera sesión. */
    RISA,
    PALIACATE(Prenda.PALIACATE),
    /** Con el primer ciclo completo. */
    DORMIDO,
    LENTES(Prenda.LENTES),
}

fun retratosGanados(sesiones: Int, cicloCompleto: Boolean, mejorRacha: Int): List<Retrato> = Retrato.entries.filter {
    when (it) {
        Retrato.RISA -> sesiones > 0
        Retrato.DORMIDO -> cicloCompleto
        else -> it.prenda?.ganada(mejorRacha) == true
    }
}
