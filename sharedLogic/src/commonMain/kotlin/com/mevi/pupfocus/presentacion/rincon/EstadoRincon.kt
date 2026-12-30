package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.dominio.premios.Lugar

/**
 * Un lugar de la casa. detras y delante son los objetos que se dibujan antes y después de Ramón;
 * si está cerrado, son sus siluetas y Ramón no está.
 */
data class EstadoRincon(
    val lugar: Lugar,
    val nombre: String,
    val detalle: String,
    val hayAnterior: Boolean,
    val haySiguiente: Boolean,
    val detras: List<String>,
    val delante: List<String>,
    val panel: PanelDelRincon,
) {
    val cerrado: Boolean get() = panel is LugarCerrado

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
