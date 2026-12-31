package com.mevi.pupfocus.dominio.premios

enum class Prenda(val racha: Int, val enElCuello: Boolean) {
    PALIACATE(0, enElCuello = true),
    GORRO(3, enElCuello = false),
    CORBATA(5, enElCuello = true),
    LENTES(10, enElCuello = false),
    CAPA(20, enElCuello = true);

    fun ganada(mejorRacha: Int): Boolean = mejorRacha >= racha
}

fun Set<Prenda>.ponerOQuitar(prenda: Prenda): Set<Prenda> = when {
    prenda in this -> this - prenda
    prenda.enElCuello -> filterNot { it.enElCuello }.toSet() + prenda
    else -> this + prenda
}
