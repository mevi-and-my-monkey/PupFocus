package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.casosdeuso.ArregloDelRincon
import com.mevi.pupfocus.dominio.premios.Prenda

data class EstadoRopa(val detalle: String, val prendas: List<Opcion>, val atuendo: Atuendo)

/** Lo que Ramón lleva puesto. cuello es el id de la prenda, o null si no trae nada. */
data class Atuendo(val cuello: String?, val lentes: Boolean, val gorro: Boolean)

class PresentadorRopa(private val arreglo: ArregloDelRincon) {
    fun estado(): EstadoRopa {
        val ganada = arreglo.ropaGanada()
        val puesta = arreglo.ropaPuesta()
        return EstadoRopa(
            detalle = "${ganada.size} de ${Prenda.entries.size}",
            prendas = Prenda.entries.map {
                Opcion(
                    id = it.id,
                    nombre = it.name.lowercase().replaceFirstChar(Char::uppercase),
                    puesto = it in puesta,
                    falta = if (it in ganada) null else "racha de ${it.racha}",
                )
            },
            atuendo = Atuendo(
                cuello = puesta.firstOrNull { it.enElCuello }?.id,
                lentes = Prenda.LENTES in puesta,
                gorro = Prenda.GORRO in puesta,
            ),
        )
    }

    fun ponerOQuitar(prenda: String) {
        Prenda.entries.firstOrNull { it.id == prenda }?.let(arreglo::ponerOQuitar)
    }

    private val Prenda.id: String get() = name.lowercase()
}
