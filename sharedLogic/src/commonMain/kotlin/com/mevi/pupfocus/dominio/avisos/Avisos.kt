package com.mevi.pupfocus.dominio.avisos

import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.Tramo

enum class Sonido { DESCANSO, UN_MINUTO, SESION }

/** Los botones del aviso. */
enum class AccionDeAviso(val texto: String) {
    CINCO_MINUTOS_MAS("5 minutos más"),
    HOY_YA_NO("Hoy ya no"),
}

data class Aviso(
    val cuando: Long,
    val titulo: String,
    val texto: String,
    val sonido: Sonido,
    val acciones: List<AccionDeAviso> = emptyList(),
)

interface ProgramadorDeAvisos {
    /** Cambia todos los avisos programados por estos. Con una lista vacía solo los cancela. */
    fun programar(avisos: List<Aviso>)
}

/**
 * Los avisos que faltan del ciclo, para programarlos juntos.
 * Deja fuera los que ya pasaron y el del tramo que empieza en este momento.
 */
fun avisosDe(plan: List<Tramo>, ciclo: Int, ahora: Long): List<Aviso> =
    plan.flatMap { avisosDelTramo(it, ciclo) }.filter { it.cuando > ahora }

private fun avisosDelTramo(tramo: Tramo, ciclo: Int): List<Aviso> = when (tramo.fase) {
    Fase.FOCO -> listOf(
        Aviso(
            cuando = tramo.inicio,
            titulo = "¡A concentrarse!",
            texto = "Ya empezó tu sesión ${tramo.sesion} de $ciclo.",
            sonido = Sonido.SESION,
            acciones = AccionDeAviso.entries,
        ),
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
