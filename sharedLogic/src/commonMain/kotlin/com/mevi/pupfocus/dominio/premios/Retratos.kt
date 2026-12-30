package com.mevi.pupfocus.dominio.premios

enum class Retrato(val prenda: Prenda? = null) {
    GORRO(Prenda.GORRO),
    CORBATA(Prenda.CORBATA),
    RISA,
    PALIACATE(Prenda.PALIACATE),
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
