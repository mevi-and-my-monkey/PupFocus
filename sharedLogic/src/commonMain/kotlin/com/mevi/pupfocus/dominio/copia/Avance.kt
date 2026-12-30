package com.mevi.pupfocus.dominio.copia

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.premios.conSesion
import com.mevi.pupfocus.dominio.rincon.Rincon
import com.mevi.pupfocus.dominio.sesiones.SesionHecha

data class Avance(val preferencias: Preferencias, val sesiones: List<SesionHecha>, val racha: Racha)

fun Avance.paraLaNube(): Avance = copy(sesiones = sesiones.filter { it.cuenta != null })

data class Preferencias(val nombre: String, val rincon: Rincon, val ajustes: Ajustes)

data class CopiaHecha(val cuenta: String, val momento: Long, val preferencias: Preferencias)

interface RepositorioDeCopia {
    fun leer(): CopiaHecha?
    fun guardar(copia: CopiaHecha?)
}

interface CopiaEnLaNube {
    fun leer(cuenta: String, alTerminar: (Avance?, Falla?) -> Unit)
    fun guardar(cuenta: String, avance: Avance, alTerminar: (Falla?) -> Unit)
    fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit)
}

fun juntar(telefono: Avance, nube: Avance, ultimaCopia: Preferencias?, calendario: Calendario): Avance {
    val sesiones = juntarSesiones(telefono.sesiones, nube.sesiones)
    return Avance(
        preferencias = juntarPreferencias(telefono.preferencias, nube.preferencias, ultimaCopia),
        sesiones = sesiones,
        racha = juntarRachas(telefono.racha, nube.racha, rachaDe(sesiones, calendario)),
    )
}

private fun juntarSesiones(telefono: List<SesionHecha>, nube: List<SesionHecha>): List<SesionHecha> =
    (telefono + nube)
        .groupBy { it.id }
        .map { (_, iguales) -> iguales.firstOrNull { it.cuenta != null } ?: iguales.first() }
        .sortedBy { it.fin }

private fun juntarPreferencias(telefono: Preferencias, nube: Preferencias, antes: Preferencias?) = Preferencias(
    nombre = elegir(telefono.nombre, nube.nombre, antes?.nombre).ifEmpty { telefono.nombre.ifEmpty { nube.nombre } },
    rincon = elegir(telefono.rincon, nube.rincon, antes?.rincon),
    ajustes = elegir(telefono.ajustes, nube.ajustes, antes?.ajustes),
)

private fun <T : Any> elegir(telefono: T, nube: T, antes: T?): T =
    if (antes != null && telefono != antes) telefono else nube

private fun juntarRachas(vararg rachas: Racha): Racha =
    rachas.maxWith(compareBy({ it.ultimoDia }, { it.dias })).copy(mejor = rachas.maxOf { it.mejor })

private fun rachaDe(sesiones: List<SesionHecha>, calendario: Calendario): Racha =
    sesiones.fold(Racha(0, 0)) { racha, sesion -> racha.conSesion(calendario.diaDe(sesion.fin)) }
