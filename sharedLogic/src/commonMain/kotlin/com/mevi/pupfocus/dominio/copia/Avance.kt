package com.mevi.pupfocus.dominio.copia

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.premios.conSesion
import com.mevi.pupfocus.dominio.rincon.Rincon
import com.mevi.pupfocus.dominio.sesiones.SesionHecha

/** Todo lo que se copia a la cuenta. El ciclo en curso no: es de cada teléfono. */
data class Avance(val preferencias: Preferencias, val sesiones: List<SesionHecha>, val racha: Racha)

/** Las sesiones sin responder esperan: así Ramón no pregunta por ellas en otro teléfono. */
fun Avance.paraLaNube(): Avance = copy(sesiones = sesiones.filter { it.cuenta != null })

/** Lo que la persona elige. Los ajustes van sin avisos, porque el permiso es de cada teléfono. */
data class Preferencias(val nombre: String, val rincon: Rincon, val ajustes: Ajustes)

/** La última copia que se hizo en este teléfono, con lo que la persona tenía elegido entonces. */
data class CopiaHecha(val cuenta: String, val momento: Long, val preferencias: Preferencias)

interface RepositorioDeCopia {
    fun leer(): CopiaHecha?
    fun guardar(copia: CopiaHecha?)
}

/** La copia que guarda la cuenta. Avisa al terminar, en el hilo de la pantalla. */
interface CopiaEnLaNube {
    /** Sin falla y sin avance, la cuenta todavía no tiene copia. */
    fun leer(cuenta: String, alTerminar: (Avance?, Falla?) -> Unit)
    fun guardar(cuenta: String, avance: Avance, alTerminar: (Falla?) -> Unit)
    fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit)
}

/**
 * Junta lo de este teléfono con lo de la cuenta, sin borrar ninguna sesión.
 * Lo elegido se queda como en la cuenta, salvo lo que cambió aquí después de la última copia.
 */
fun juntar(telefono: Avance, nube: Avance, ultimaCopia: Preferencias?, calendario: Calendario): Avance {
    val sesiones = juntarSesiones(telefono.sesiones, nube.sesiones)
    return Avance(
        preferencias = juntarPreferencias(telefono.preferencias, nube.preferencias, ultimaCopia),
        sesiones = sesiones,
        racha = juntarRachas(telefono.racha, nube.racha, rachaDe(sesiones, calendario)),
    )
}

/** Por su identificador. Una que ya tiene respuesta gana a la misma sin responder. */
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

/** Con sesiones de dos teléfonos, la racha junta puede ser más larga que las dos. */
private fun juntarRachas(vararg rachas: Racha): Racha =
    rachas.maxWith(compareBy({ it.ultimoDia }, { it.dias })).copy(mejor = rachas.maxOf { it.mejor })

private fun rachaDe(sesiones: List<SesionHecha>, calendario: Calendario): Racha =
    sesiones.fold(Racha(0, 0)) { racha, sesion -> racha.conSesion(calendario.diaDe(sesion.fin)) }
