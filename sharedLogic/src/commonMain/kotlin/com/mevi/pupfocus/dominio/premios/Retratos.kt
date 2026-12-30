package com.mevi.pupfocus.dominio.premios

/** Cada retrato recuerda algo que ya se logró; ninguno se pierde. */
enum class Retrato { GORRO, CORBATA, RISA, PALIACATE, DORMIDO, LENTES }

fun retratosGanados(sesiones: Int, cicloCompleto: Boolean, mejorRacha: Int): List<Retrato> = Retrato.entries.filter {
    when (it) {
        Retrato.PALIACATE -> Prenda.PALIACATE.ganada(mejorRacha)
        Retrato.GORRO -> Prenda.GORRO.ganada(mejorRacha)
        Retrato.CORBATA -> Prenda.CORBATA.ganada(mejorRacha)
        Retrato.LENTES -> Prenda.LENTES.ganada(mejorRacha)
        Retrato.RISA -> sesiones > 0
        Retrato.DORMIDO -> cicloCompleto
    }
}
