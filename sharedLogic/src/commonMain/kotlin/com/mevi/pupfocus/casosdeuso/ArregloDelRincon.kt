package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.premios.Prenda
import com.mevi.pupfocus.dominio.premios.ganados
import com.mevi.pupfocus.dominio.premios.ponerOQuitar
import com.mevi.pupfocus.dominio.rincon.RepositorioDeRincon

/** Pone y quita los objetos de la casa y la ropa de Ramón. Solo lo que ya se ganó. */
class ArregloDelRincon(
    private val rincones: RepositorioDeRincon,
    private val registro: RegistroDeSesiones,
) {
    fun objetosPuestos(): Set<String> =
        ganados(registro.contadas()).map { it.id }.toSet() - rincones.leer().quitados

    fun ropaGanada(): Set<Prenda> = registro.mejorRacha().let { mejor ->
        Prenda.entries.filter { it.ganada(mejor) }.toSet()
    }

    fun ropaPuesta(): Set<Prenda> = rincones.leer().ropa intersect ropaGanada()

    fun ponerOQuitar(objeto: String) {
        if (ganados(registro.contadas()).none { it.id == objeto }) return
        val rincon = rincones.leer()
        val quitados = if (objeto in rincon.quitados) rincon.quitados - objeto else rincon.quitados + objeto
        rincones.guardar(rincon.copy(quitados = quitados))
    }

    fun ponerOQuitar(prenda: Prenda) {
        if (prenda in ropaGanada()) rincones.guardar(rincones.leer().copy(ropa = ropaPuesta().ponerOQuitar(prenda)))
    }
}
