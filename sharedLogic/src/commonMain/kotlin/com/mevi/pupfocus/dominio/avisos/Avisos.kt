package com.mevi.pupfocus.dominio.avisos

import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.continuar
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.tramoEn

/** NINGUNO es para cuando los ladridos están apagados. */
enum class Sonido { DESCANSO, UN_MINUTO, SESION, NINGUNO }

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

/** En pausa no hay avisos, salvo que la pausa termine sola: entonces avisa y después siguen los del plan. */
fun avisosDe(ciclo: Ciclo, ahora: Long): List<Aviso> {
    val sigueEn = ciclo.pausaHasta
    return when {
        !ciclo.enPausa -> avisosDe(ciclo.plan, ciclo.sesiones, ahora)
        sigueEn == null -> emptyList()
        else -> listOfNotNull(ciclo.tramoEn(ahora)?.let { terminaLaPausa(sigueEn, it.sesion, ciclo.sesiones) }) +
            avisosDe(ciclo.continuar(sigueEn).plan, ciclo.sesiones, sigueEn)
    }
}

private fun terminaLaPausa(cuando: Long, sesion: Int, ciclo: Int) = Aviso(
    cuando = cuando,
    titulo = "¡A concentrarse!",
    texto = "Ya terminó la pausa. Sigue tu sesión $sesion de $ciclo.",
    sonido = Sonido.SESION,
)

/**
 * Los avisos que faltan del ciclo, para programarlos juntos.
 * Deja fuera los que ya pasaron y el del tramo que empieza en este momento.
 */
fun avisosDe(plan: List<Tramo>, ciclo: Int, ahora: Long): List<Aviso> =
    plan.flatMap { avisosDelTramo(it, ciclo, esElUltimo = it == plan.last()) }.filter { it.cuando > ahora }

/** Después del último descanso no empieza nada solo: por eso pregunta. */
private fun avisosDelTramo(tramo: Tramo, ciclo: Int, esElUltimo: Boolean): List<Aviso> = when (tramo.fase) {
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
        terminaElDescanso(tramo).takeIf { esElUltimo },
    )
    Fase.LARGO -> listOf(empiezaDescanso(tramo), terminaElDescanso(tramo))
}

private fun terminaElDescanso(tramo: Tramo) =
    Aviso(tramo.fin, "Ramón ya despertó", "¿Empezamos otra?", Sonido.SESION)

private fun empiezaDescanso(tramo: Tramo): Aviso {
    val minutos = (tramo.fin - tramo.inicio) / MINUTO_MS
    val duracion = if (minutos == 1L) "1 minuto" else "$minutos minutos"
    return Aviso(tramo.inicio, "¡Lo lograste!", "Ramón ya se echó a descansar. Tienes $duracion.", Sonido.DESCANSO)
}
