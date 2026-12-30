package com.mevi.pupfocus.dominio.avisos

import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.Tramo

enum class Sonido { DESCANSO, UN_MINUTO, SESION }

data class Aviso(val cuando: Long, val titulo: String, val texto: String, val sonido: Sonido)

/**
 * Los avisos que faltan del ciclo, para programarlos juntos.
 * Deja fuera los que ya pasaron y el del tramo que empieza en este momento.
 */
fun avisosDe(plan: List<Tramo>, ciclo: Int, ahora: Long): List<Aviso> =
    plan.flatMap { avisosDelTramo(it, ciclo) }.filter { it.cuando > ahora }

private fun avisosDelTramo(tramo: Tramo, ciclo: Int): List<Aviso> = when (tramo.fase) {
    Fase.FOCO -> listOf(
        Aviso(tramo.inicio, "¡A concentrarse!", "Ya empezó tu sesión ${tramo.sesion} de $ciclo.", Sonido.SESION),
    )
    Fase.CORTO -> listOfNotNull(
        empiezaDescanso(tramo),
        Aviso(tramo.fin - MINUTO_MS, "Empezamos en 1 minuto", "Ramón ya se está despertando.", Sonido.UN_MINUTO)
            .takeIf { it.cuando > tramo.inicio },
    )
    Fase.LARGO -> listOf(
        empiezaDescanso(tramo),
        Aviso(tramo.fin, "Ramón ya despertó", "¿Empezamos otra?", Sonido.SESION),
    )
}

private fun empiezaDescanso(tramo: Tramo): Aviso {
    val minutos = (tramo.fin - tramo.inicio) / MINUTO_MS
    val duracion = if (minutos == 1L) "1 minuto" else "$minutos minutos"
    return Aviso(tramo.inicio, "¡Lo lograste!", "Ramón ya se echó a descansar. Tienes $duracion.", Sonido.DESCANSO)
}
