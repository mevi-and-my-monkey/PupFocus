package com.mevi.pupfocus.dominio.ciclo

enum class Fase { FOCO, CORTO, LARGO }

/** inicio y fin en milisegundos (hora del teléfono). */
data class Tramo(val fase: Fase, val sesion: Int, val inicio: Long, val fin: Long)

internal const val MINUTO_MS = 60_000L

/** Calcula el ciclo completo de una vez, al tocar "Empezar". */
fun planCiclo(inicio: Long, foco: Int, corto: Int, largo: Int, ciclo: Int, desde: Int = 1): List<Tramo> {
    val plan = mutableListOf<Tramo>()
    var t = inicio
    for (n in desde..ciclo) {
        plan += Tramo(Fase.FOCO, n, t, t + foco * MINUTO_MS)
        t += foco * MINUTO_MS
        val (fase, min) = if (n < ciclo) Fase.CORTO to corto else Fase.LARGO to largo
        plan += Tramo(fase, n, t, t + min * MINUTO_MS)
        t += min * MINUTO_MS
    }
    return plan
}

fun tramoActual(plan: List<Tramo>, ahora: Long): Tramo? =
    plan.firstOrNull { ahora >= it.inicio && ahora < it.fin }

/** Recorre lo que falta: sirve al continuar después de una pausa. */
fun recorrer(plan: List<Tramo>, pausadoEn: Long, ahora: Long): List<Tramo> {
    val d = ahora - pausadoEn
    return plan.filter { it.fin > pausadoEn }.map { it.copy(inicio = it.inicio + d, fin = it.fin + d) }
}

/** Sesiones que terminaron mientras la app no se abrió. Si son 2 o más, Ramón pregunta. */
fun sesionesTerminadas(plan: List<Tramo>, desde: Long, ahora: Long): List<Tramo> =
    plan.filter { it.fase == Fase.FOCO && it.fin > desde && it.fin <= ahora }

/** A qué hora acaba la última sesión, sin contar el descanso largo. */
fun finDeLasSesiones(plan: List<Tramo>): Long? = plan.lastOrNull { it.fase == Fase.FOCO }?.fin
