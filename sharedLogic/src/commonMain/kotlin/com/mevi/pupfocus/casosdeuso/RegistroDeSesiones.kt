package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.ciclo.RepositorioDeCiclo
import com.mevi.pupfocus.dominio.ciclo.alDia
import com.mevi.pupfocus.dominio.ciclo.terminadasEn
import com.mevi.pupfocus.dominio.premios.RepositorioDeRacha
import com.mevi.pupfocus.dominio.premios.conSesion
import com.mevi.pupfocus.dominio.premios.visible
import com.mevi.pupfocus.dominio.sesiones.RepositorioDeSesiones
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import com.mevi.pupfocus.dominio.sesiones.sesionesHechas

class RegistroDeSesiones(
    private val ciclos: RepositorioDeCiclo,
    private val sesiones: RepositorioDeSesiones,
    private val rachas: RepositorioDeRacha,
    private val calendario: Calendario,
) {
    fun ponerAlDia(ahora: Long): List<SesionHecha> {
        val ciclo = ciclos.leer()?.alDia(ahora) ?: return emptyList()
        val nuevas = sesionesHechas(ciclo.terminadasEn(ahora), ciclo.actividad, ciclo.sesiones)
        if (nuevas.isEmpty()) return nuevas
        sesiones.guardar(sesiones.leer() + nuevas)
        rachas.guardar(nuevas.fold(rachas.leer()) { racha, sesion -> racha.conSesion(calendario.diaDe(sesion.fin)) })
        ciclos.guardar(ciclo.copy(vistoHasta = ahora))
        return nuevas
    }

    fun porConfirmar(): List<SesionHecha> = sesiones.leer().filter { it.cuenta == null }

    fun confirmar(hechas: Set<String>) = sesiones.guardar(
        sesiones.leer().map { if (it.cuenta == null) it.copy(cuenta = it.id in hechas) else it },
    )

    fun hechas(): List<SesionHecha> = sesiones.leer().filter { it.cuenta == true }

    fun contadas(): Int = hechas().size

    fun diasDeRacha(ahora: Long): Int = rachas.leer().visible(calendario.diaDe(ahora))

    fun mejorRacha(): Int = rachas.leer().mejor
}
