package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.dominio.premios.Lugar
import com.mevi.pupfocus.dominio.premios.OBJETOS
import com.mevi.pupfocus.dominio.premios.Objeto

private val ORDEN_EN_ESCENA = listOf(
    "librero", "tapete", "cuadro", "planta", "lampara", "cojin",
    "luna", "canasta", "camagris", "pato", "gato", "cobija",
    "refri", "reloj", "repisa", "mesita", "croquetas", "plato",
    "luces", "casita", "macetas", "alberca", "pelota", "hueso",
)

internal const val DELANTE_DE_RAMON = "cobija"

internal fun objetosDe(lugar: Lugar): List<Objeto> =
    OBJETOS.filter { it.lugar == lugar }.sortedBy { ORDEN_EN_ESCENA.indexOf(it.id) }

internal fun enCasillas(lugar: Lugar): List<Objeto> = objetosDe(lugar).sortedBy { it.id == "librero" }

internal fun Lugar.nombre(): String = when (this) {
    Lugar.SALA -> "Sala"
    Lugar.RECAMARA -> "Recámara"
    Lugar.COCINA -> "Cocina"
    Lugar.PATIO -> "Patio"
}

internal val Lugar.esFemenino: Boolean get() = this != Lugar.PATIO

internal fun Lugar.conArticulo(): String = "${if (esFemenino) "la" else "el"} ${nombre().lowercase()}"

private val FEMENINOS = setOf(
    "lampara", "planta", "cobija", "camagris", "luna", "canasta", "mesita", "repisa", "pelota", "casita", "alberca",
)
private val PLURALES = setOf("croquetas", "macetas", "luces")

internal fun Objeto.conArticulo(): String {
    val articulo = when (id) {
        in PLURALES -> "las"
        in FEMENINOS -> "la"
        else -> "el"
    }
    return "$articulo ${nombre.lowercase()}"
}
