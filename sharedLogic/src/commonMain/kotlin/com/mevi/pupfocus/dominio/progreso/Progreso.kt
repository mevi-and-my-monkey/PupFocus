package com.mevi.pupfocus.dominio.progreso

import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.calendario.lunesDe
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.sesiones.SesionHecha

/** Minutos de lunes a domingo de esta semana. Cada sesión va en el día en que terminó, igual que la racha. */
fun minutosDeLaSemana(sesiones: List<SesionHecha>, hoy: Long, calendario: Calendario): List<Int> {
    val lunes = lunesDe(hoy)
    val porDia = sesiones.groupBy({ calendario.diaDe(it.fin) - lunes }, { it.minutos })
    return (0L..6L).map { porDia[it]?.sum() ?: 0 }
}

/** Sesiones seguidas de la misma actividad. */
data class Bloque(val sesiones: List<SesionHecha>) {
    val actividad: Actividad get() = sesiones.first().actividad
    val inicio: Long get() = sesiones.first().inicio
    val minutos: Int get() = sesiones.sumOf { it.minutos }
}

data class DiaConSesiones(val dia: Long, val bloques: List<Bloque>)

/** Del día más nuevo al más viejo; dentro de cada día, de la mañana a la noche. */
fun historialDe(sesiones: List<SesionHecha>, calendario: Calendario): List<DiaConSesiones> = sesiones
    .sortedBy { it.inicio }
    .groupBy { calendario.diaDe(it.fin) }
    .map { (dia, delDia) -> DiaConSesiones(dia, enBloques(delDia)) }
    .sortedByDescending { it.dia }

private fun enBloques(sesiones: List<SesionHecha>): List<Bloque> =
    sesiones.fold(emptyList()) { bloques, sesion ->
        val ultimo = bloques.lastOrNull()
        if (ultimo != null && sesion.sigueA(ultimo.sesiones.last())) {
            bloques.dropLast(1) + Bloque(ultimo.sesiones + sesion)
        } else {
            bloques + Bloque(listOf(sesion))
        }
    }

private fun SesionHecha.sigueA(anterior: SesionHecha): Boolean =
    actividad == anterior.actividad && inicio - anterior.fin < SEPARACION_MS

/** Con una hora o más entre dos sesiones, ya es otro momento del día. */
private const val SEPARACION_MS = 60 * MINUTO_MS
