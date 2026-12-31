package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.dominio.premios.Lugar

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
    val seViste: Boolean get() = !hayAnterior
}

sealed interface PanelDelRincon

data class LugarAbierto(val objetos: List<Opcion>) : PanelDelRincon

data class LugarCerrado(val explicacion: String, val boton: String) : PanelDelRincon

data class Opcion(val id: String, val nombre: String, val puesto: Boolean, val falta: String?) {
    val esAncha: Boolean get() = id in ANCHAS
}

private val ANCHAS = setOf(
    "tapete", "cojin", "camagris", "repisa", "plato", "luces", "alberca", "hueso",
    "paliacate", "gorro", "corbata", "lentes", "capa",
)
