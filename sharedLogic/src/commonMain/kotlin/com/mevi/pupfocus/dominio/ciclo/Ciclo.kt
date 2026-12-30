package com.mevi.pupfocus.dominio.ciclo

enum class Actividad { ESTUDIAR, TRABAJAR, LEER }

/**
 * El ciclo que está en curso. Con pausadoEn, el tiempo está detenido a esa hora; con pausaHasta, sigue solo.
 * Las sesiones que terminaron después de vistoHasta todavía no se anotan.
 * empezo lo distingue de los demás: no cambia aunque las pausas recorran el plan.
 */
data class Ciclo(
    val plan: List<Tramo>,
    val sesiones: Int,
    val actividad: Actividad,
    val pausadoEn: Long? = null,
    val pausaHasta: Long? = null,
    val vistoHasta: Long = plan.firstOrNull()?.inicio ?: 0,
    val empezo: Long = plan.firstOrNull()?.inicio ?: 0,
)

val Ciclo.enPausa: Boolean get() = pausadoEn != null

/** null cuando ya terminó el descanso largo. */
fun Ciclo.tramoEn(ahora: Long): Tramo? = tramoActual(plan, horaDelCiclo(ahora))

fun Ciclo.faltaEn(ahora: Long): Long = tramoEn(ahora)?.let { it.fin - horaDelCiclo(ahora) } ?: 0

/** Sin minutos, espera hasta que la persona continúe. */
fun Ciclo.pausar(ahora: Long, minutos: Int? = null): Ciclo =
    if (tramoEn(ahora) == null) {
        this
    } else {
        copy(pausadoEn = horaDelCiclo(ahora), pausaHasta = minutos?.let { ahora + it * MINUTO_MS })
    }

fun Ciclo.continuar(ahora: Long): Ciclo =
    if (pausadoEn == null) this else sinPausa(recorrer(plan, pausadoEn, ahora))

/** Si la pausa ya terminó sola, el plan sigue desde esa hora aunque la app haya estado cerrada. */
fun Ciclo.alDia(ahora: Long): Ciclo =
    if (pausaHasta != null && ahora >= pausaHasta) continuar(pausaHasta) else this

/** Sesiones que terminaron y todavía no se anotan. */
fun Ciclo.terminadasEn(ahora: Long): List<Tramo> = sesionesTerminadas(plan, vistoHasta, horaDelCiclo(ahora))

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
    return sinPausa(listOf(descanso) + resto)
}

private fun Ciclo.desdeElTramo(tramo: Tramo, ahora: Long): Ciclo =
    sinPausa(recorrer(plan, pausadoEn = tramo.inicio, ahora = ahora))

private fun Ciclo.sinPausa(plan: List<Tramo>): Ciclo = copy(plan = plan, pausadoEn = null, pausaHasta = null)

/** En pausa la hora no avanza. Si el reloj del teléfono se atrasa, el ciclo no empieza antes de su inicio. */
private fun Ciclo.horaDelCiclo(ahora: Long): Long =
    pausadoEn ?: ahora.coerceAtLeast(plan.firstOrNull()?.inicio ?: ahora)

/**
 * La sesión que espera a que se toque "Empezar", cuando el plan se quedó en un descanso corto.
 * Si pasa mucho rato, el ciclo se da por terminado.
 */
fun Ciclo.sesionQueEspera(ahora: Long): Int? {
    val ultimo = plan.lastOrNull()?.takeIf { it.fase == Fase.CORTO && !enPausa } ?: return null
    return (ultimo.sesion + 1).takeIf { ahora - ultimo.fin in 0..<ESPERA_MS }
}

private const val ESPERA_MS = 60 * MINUTO_MS

interface RepositorioDeCiclo {
    fun leer(): Ciclo?
    fun guardar(ciclo: Ciclo?)
}
