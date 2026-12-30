package com.mevi.pupfocus.dominio.ajustes

import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.planCiclo

/** Minutos de cada tramo, sesiones por ciclo y lo que se prende o se apaga. */
data class Ajustes(
    val foco: Int = 25,
    val corto: Int = 5,
    val largo: Int = 15,
    val ciclo: Int = 4,
    /** null mientras no se le ha preguntado a la persona. */
    val avisos: Boolean? = null,
    /** Apagado, después de cada descanso espera a que se toque "Empezar". */
    val automatico: Boolean = true,
    val ladridos: Boolean = true,
    /** null mientras sigue al teléfono. */
    val modoNoche: Boolean? = null,
)

/** Lo que se cambia con los botones de menos y más. */
enum class Medida(internal val limites: IntRange, internal val paso: Int) {
    FOCO(5..90, paso = 5),
    CORTO(1..30, paso = 1),
    LARGO(5..60, paso = 5),
    SESIONES(2..8, paso = 1),
}

fun Ajustes.valorDe(medida: Medida): Int = when (medida) {
    Medida.FOCO -> foco
    Medida.CORTO -> corto
    Medida.LARGO -> largo
    Medida.SESIONES -> ciclo
}

fun Ajustes.puedeSumar(medida: Medida): Boolean = valorDe(medida) < medida.limites.last
fun Ajustes.puedeRestar(medida: Medida): Boolean = valorDe(medida) > medida.limites.first
fun Ajustes.sumar(medida: Medida): Ajustes = con(medida, valorDe(medida) + medida.paso)
fun Ajustes.restar(medida: Medida): Ajustes = con(medida, valorDe(medida) - medida.paso)

private fun Ajustes.con(medida: Medida, valor: Int): Ajustes {
    val nuevo = valor.coerceIn(medida.limites)
    return when (medida) {
        Medida.FOCO -> copy(foco = nuevo)
        Medida.CORTO -> copy(corto = nuevo)
        Medida.LARGO -> copy(largo = nuevo)
        Medida.SESIONES -> copy(ciclo = nuevo)
    }
}

fun Ajustes.esDeNoche(telefonoDeNoche: Boolean): Boolean = modoNoche ?: telefonoDeNoche

/** Si queda igual que el teléfono, lo vuelve a seguir. */
fun Ajustes.conModoNoche(prendido: Boolean, telefonoDeNoche: Boolean): Ajustes =
    copy(modoNoche = prendido.takeIf { it != telefonoDeNoche })

/** El ciclo completo, o lo que falta de él desde una sesión. */
fun Ajustes.planDesde(ahora: Long, sesion: Int = 1): List<Tramo> =
    planCiclo(ahora, foco, corto, largo, ciclo, desde = sesion)

/** Lo que corre solo al tocar "Empezar": todo, o una sesión con su descanso. */
fun Ajustes.planAlEmpezar(ahora: Long, sesion: Int): List<Tramo> =
    planDesde(ahora, sesion).let { if (automatico) it else it.take(2) }

interface RepositorioDeAjustes {
    fun leer(): Ajustes
    fun guardar(ajustes: Ajustes)
}
