package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.escena.Escena
import com.mevi.pupfocus.dominio.escena.RepositorioDeTurno
import com.mevi.pupfocus.dominio.escena.escena
import com.mevi.pupfocus.dominio.escena.para
import com.mevi.pupfocus.dominio.premios.Prenda

/** Elige qué hace Ramón en cada sesión y lo recuerda, para que no cambie a la mitad ni al cerrar la app. */
class EleccionDeEscena(
    private val turnos: RepositorioDeTurno,
    private val arreglo: ArregloDelRincon,
) {
    fun de(ciclo: Ciclo, sesion: Int): Escena {
        val anterior = turnos.leer()
        val turno = anterior.para(ciclo.empezo, sesion, ciclo.actividad, Prenda.GORRO in arreglo.ropaPuesta())
        if (turno != anterior) turnos.guardar(turno)
        return turno.escena()
    }

    fun olvidar() = turnos.guardar(null)
}
