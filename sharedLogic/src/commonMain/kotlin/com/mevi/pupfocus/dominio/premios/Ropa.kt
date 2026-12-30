package com.mevi.pupfocus.dominio.premios

/** racha son los días seguidos con los que se gana. En el cuello solo cabe una. */
enum class Prenda(val racha: Int, val enElCuello: Boolean) {
    PALIACATE(0, enElCuello = true),
    GORRO(3, enElCuello = false),
    CORBATA(5, enElCuello = true),
    LENTES(10, enElCuello = false),
    CAPA(20, enElCuello = true);

    fun ganada(mejorRacha: Int): Boolean = mejorRacha >= racha
}

/** Se pone, y quita lo que estorba en el cuello; si ya estaba puesta, se quita. */
fun Set<Prenda>.ponerOQuitar(prenda: Prenda): Set<Prenda> = when {
    prenda in this -> this - prenda
    prenda.enElCuello -> filterNot { it.enElCuello }.toSet() + prenda
    else -> this + prenda
}
