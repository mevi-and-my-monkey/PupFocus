package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.dominio.premios.Lugar

/**
 * Un lugar de la casa, listo para dibujarse. detras y delante son los objetos que van antes
 * y después de Ramón; si está cerrada, son sus siluetas y Ramón no está.
 */
data class Habitacion(
    val lugar: Lugar,
    val detras: List<String>,
    val delante: List<String> = emptyList(),
    val cerrada: Boolean = false,
)

data class EstadoRincon(
    val habitacion: Habitacion,
    val nombre: String,
    val detalle: String,
    val hayAnterior: Boolean,
    val haySiguiente: Boolean,
    val panel: PanelDelRincon,
) {
    /** "Vestirlo" está en el primer lugar, donde no hace falta la flecha de regresar. */
    val seViste: Boolean get() = !hayAnterior
}

sealed interface PanelDelRincon

data class LugarAbierto(val objetos: List<Opcion>) : PanelDelRincon

/** boton lleva al lugar anterior, que es el que hay que completar. */
data class LugarCerrado(val explicacion: String, val boton: String) : PanelDelRincon

/** Un objeto o una prenda. falta dice cuánto falta para ganarlo; null si ya se ganó. */
data class Opcion(val id: String, val nombre: String, val puesto: Boolean, val falta: String?) {
    /** Su dibujo es más ancho que alto, y cabe un poco más grande en su casilla. */
    val esAncha: Boolean get() = id in ANCHAS
}

private val ANCHAS = setOf(
    "tapete", "cojin", "camagris", "repisa", "plato", "luces", "alberca", "hueso",
    "paliacate", "gorro", "corbata", "lentes", "capa",
)
