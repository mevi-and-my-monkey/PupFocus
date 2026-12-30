package com.mevi.pupfocus.dominio.premios

enum class Lugar { SALA, RECAMARA, COCINA, PATIO }

/** alGanarlo es el nombre que se lee en "Sesión completa". */
data class Objeto(
    val id: String,
    val nombre: String,
    val lugar: Lugar,
    val sesion: Int,
    val alGanarlo: String = nombre,
)

val OBJETOS = listOf(
    Objeto("tapete", "Tapete", Lugar.SALA, 1), Objeto("lampara", "Lámpara", Lugar.SALA, 3, "Lámpara cálida"),
    Objeto("planta", "Planta", Lugar.SALA, 5), Objeto("cuadro", "Cuadro", Lugar.SALA, 7),
    Objeto("cojin", "Cojín", Lugar.SALA, 9), Objeto("librero", "Librero", Lugar.SALA, 11),
    Objeto("camagris", "Cama gris", Lugar.RECAMARA, 14), Objeto("cobija", "Cobija", Lugar.RECAMARA, 17),
    Objeto("pato", "Pato", Lugar.RECAMARA, 20), Objeto("gato", "Gato", Lugar.RECAMARA, 23),
    Objeto("luna", "Luna", Lugar.RECAMARA, 26), Objeto("canasta", "Canasta", Lugar.RECAMARA, 29),
    Objeto("plato", "Plato", Lugar.COCINA, 33), Objeto("croquetas", "Croquetas", Lugar.COCINA, 37),
    Objeto("reloj", "Reloj", Lugar.COCINA, 41), Objeto("mesita", "Mesita", Lugar.COCINA, 45),
    Objeto("repisa", "Repisa", Lugar.COCINA, 49), Objeto("refri", "Refri", Lugar.COCINA, 53),
    Objeto("pelota", "Pelota", Lugar.PATIO, 57), Objeto("hueso", "Hueso", Lugar.PATIO, 61),
    Objeto("macetas", "Macetas", Lugar.PATIO, 65), Objeto("luces", "Luces", Lugar.PATIO, 69),
    Objeto("casita", "Casita", Lugar.PATIO, 73), Objeto("alberca", "Alberca", Lugar.PATIO, 77),
)

fun ganados(sesiones: Int) = OBJETOS.filter { it.sesion <= sesiones }
fun premioDe(sesiones: Int) = OBJETOS.firstOrNull { it.sesion == sesiones }
fun siguiente(sesiones: Int) = OBJETOS.firstOrNull { it.sesion > sesiones }

/** Un lugar se abre cuando ya se ganaron todos los objetos de los anteriores. */
fun abierto(lugar: Lugar, sesiones: Int) = OBJETOS.none { it.lugar < lugar && it.sesion > sesiones }
