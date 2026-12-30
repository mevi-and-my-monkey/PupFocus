package com.mevi.pupfocus

enum class Fase { FOCO, CORTO, LARGO }

/** inicio y fin en milisegundos (hora del teléfono). */
data class Tramo(val fase: Fase, val sesion: Int, val inicio: Long, val fin: Long)

private const val MIN = 60_000L

/** Calcula el ciclo completo de una vez, al tocar "Empezar". */
fun planCiclo(inicio: Long, foco: Int, corto: Int, largo: Int, ciclo: Int, desde: Int = 1): List<Tramo> {
    val plan = mutableListOf<Tramo>()
    var t = inicio
    for (n in desde..ciclo) {
        plan += Tramo(Fase.FOCO, n, t, t + foco * MIN)
        t += foco * MIN
        val (fase, min) = if (n < ciclo) Fase.CORTO to corto else Fase.LARGO to largo
        plan += Tramo(fase, n, t, t + min * MIN)
        t += min * MIN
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

enum class Sonido { DESCANSO, UN_MINUTO, SESION }

data class Aviso(val cuando: Long, val titulo: String, val texto: String, val sonido: Sonido)

/** Todos los avisos del ciclo, para programarlos juntos. */
fun avisosDe(plan: List<Tramo>, ciclo: Int): List<Aviso> = plan.flatMap { t ->
    val min = (t.fin - t.inicio) / MIN
    when (t.fase) {
        Fase.FOCO -> if (t.sesion == 1) emptyList() else
            listOf(Aviso(t.inicio, "¡A concentrarse!", "Ya empezó tu sesión ${t.sesion} de $ciclo.", Sonido.SESION))
        Fase.CORTO -> listOfNotNull(
            Aviso(t.inicio, "¡Lo lograste!", "Ramón ya se echó a descansar. Tienes $min minutos.", Sonido.DESCANSO),
            if (min > 1) Aviso(t.fin - MIN, "Empezamos en 1 minuto", "Ramón ya se está despertando.", Sonido.UN_MINUTO) else null,
        )
        Fase.LARGO -> listOf(
            Aviso(t.inicio, "¡Lo lograste!", "Ramón ya se echó a descansar. Tienes $min minutos.", Sonido.DESCANSO),
            Aviso(t.fin, "Ramón ya despertó", "¿Empezamos otra?", Sonido.SESION),
        )
    }
}
