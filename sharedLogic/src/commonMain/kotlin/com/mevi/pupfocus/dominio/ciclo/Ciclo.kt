package com.mevi.pupfocus.dominio.ciclo

enum class Actividad { ESTUDIAR, TRABAJAR, LEER }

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

fun Ciclo.tramoEn(ahora: Long): Tramo? = tramoActual(plan, horaDelCiclo(ahora))

fun Ciclo.faltaEn(ahora: Long): Long = tramoEn(ahora)?.let { it.fin - horaDelCiclo(ahora) } ?: 0

fun Ciclo.pausar(ahora: Long, minutos: Int? = null): Ciclo =
    if (tramoEn(ahora) == null) {
        this
    } else {
        copy(pausadoEn = horaDelCiclo(ahora), pausaHasta = minutos?.let { ahora + it * MINUTO_MS })
    }

fun Ciclo.continuar(ahora: Long): Ciclo =
    if (pausadoEn == null) this else sinPausa(recorrer(plan, pausadoEn, ahora))

fun Ciclo.alDia(ahora: Long): Ciclo =
    if (pausaHasta != null && ahora >= pausaHasta) continuar(pausaHasta) else this

fun Ciclo.terminadasEn(ahora: Long): List<Tramo> = sesionesTerminadas(plan, vistoHasta, horaDelCiclo(ahora))

fun Ciclo.reiniciarTramo(ahora: Long): Ciclo {
    val tramo = tramoEn(ahora) ?: return this
    return desdeElTramo(tramo, ahora)
}

fun Ciclo.saltarTramo(ahora: Long): Ciclo {
    val siguiente = plan.getOrNull(plan.indexOf(tramoEn(ahora)) + 1) ?: return this
    return desdeElTramo(siguiente, ahora)
}

fun Ciclo.volverAlDescanso(ahora: Long, minutos: Int): Ciclo {
    val sesion = tramoEn(ahora)?.takeIf { it.fase == Fase.FOCO } ?: return this
    val descanso = Tramo(Fase.CORTO, sesion.sesion - 1, ahora, ahora + minutos * MINUTO_MS)
    val resto = recorrer(plan, pausadoEn = sesion.inicio, ahora = descanso.fin)
    return sinPausa(listOf(descanso) + resto)
}

private fun Ciclo.desdeElTramo(tramo: Tramo, ahora: Long): Ciclo =
    sinPausa(recorrer(plan, pausadoEn = tramo.inicio, ahora = ahora))

private fun Ciclo.sinPausa(plan: List<Tramo>): Ciclo = copy(plan = plan, pausadoEn = null, pausaHasta = null)

private fun Ciclo.horaDelCiclo(ahora: Long): Long =
    pausadoEn ?: ahora.coerceAtLeast(plan.firstOrNull()?.inicio ?: ahora)

fun Ciclo.sesionQueEspera(ahora: Long): Int? {
    val ultimo = plan.lastOrNull()?.takeIf { it.fase == Fase.CORTO && !enPausa } ?: return null
    return (ultimo.sesion + 1).takeIf { ahora - ultimo.fin in 0..<ESPERA_MS }
}

private const val ESPERA_MS = 60 * MINUTO_MS

interface RepositorioDeCiclo {
    fun leer(): Ciclo?
    fun guardar(ciclo: Ciclo?)
}
