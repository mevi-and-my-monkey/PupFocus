package com.mevi.pupfocus.dominio.ciclo

enum class Actividad { ESTUDIAR, TRABAJAR, LEER }

/** El ciclo que está en curso. Con pausadoEn, el tiempo está detenido a esa hora. */
data class Ciclo(
    val plan: List<Tramo>,
    val sesiones: Int,
    val actividad: Actividad,
    val pausadoEn: Long? = null,
)

val Ciclo.enPausa: Boolean get() = pausadoEn != null

/** null cuando ya terminó el descanso largo. */
fun Ciclo.tramoEn(ahora: Long): Tramo? = tramoActual(plan, horaDelCiclo(ahora))

fun Ciclo.faltaEn(ahora: Long): Long = tramoEn(ahora)?.let { it.fin - horaDelCiclo(ahora) } ?: 0

fun Ciclo.pausar(ahora: Long): Ciclo =
    if (enPausa || tramoEn(ahora) == null) this else copy(pausadoEn = horaDelCiclo(ahora))

fun Ciclo.continuar(ahora: Long): Ciclo =
    if (pausadoEn == null) this else copy(plan = recorrer(plan, pausadoEn, ahora), pausadoEn = null)

/** Repite el tramo actual desde el principio y recorre los que siguen. */
fun Ciclo.reiniciarTramo(ahora: Long): Ciclo {
    val tramo = tramoEn(ahora) ?: return this
    return desdeElTramo(tramo, ahora)
}

/** Deja el tramo actual y empieza el que sigue en este momento. */
fun Ciclo.saltarTramo(ahora: Long): Ciclo {
    val siguiente = plan.getOrNull(plan.indexOf(tramoEn(ahora)) + 1) ?: return this
    return desdeElTramo(siguiente, ahora)
}

/** Deja la sesión actual por otro rato de descanso; después empieza completa y se recorre lo que sigue. */
fun Ciclo.volverAlDescanso(ahora: Long, minutos: Int): Ciclo {
    val sesion = tramoEn(ahora)?.takeIf { it.fase == Fase.FOCO } ?: return this
    val descanso = Tramo(Fase.CORTO, sesion.sesion - 1, ahora, ahora + minutos * MINUTO_MS)
    val resto = recorrer(plan, pausadoEn = sesion.inicio, ahora = descanso.fin)
    return copy(plan = listOf(descanso) + resto, pausadoEn = null)
}

private fun Ciclo.desdeElTramo(tramo: Tramo, ahora: Long): Ciclo =
    copy(plan = recorrer(plan, pausadoEn = tramo.inicio, ahora = ahora), pausadoEn = null)

/** En pausa la hora no avanza. Si el reloj del teléfono se atrasa, el ciclo no empieza antes de su inicio. */
private fun Ciclo.horaDelCiclo(ahora: Long): Long =
    pausadoEn ?: ahora.coerceAtLeast(plan.firstOrNull()?.inicio ?: ahora)

interface RepositorioDeCiclo {
    fun leer(): Ciclo?
    fun guardar(ciclo: Ciclo?)
}
