package com.mevi.pupfocus.dominio.escena

import com.mevi.pupfocus.dominio.ciclo.Actividad

/**
 * Lo que le tocó a una sesión. En las impares Ramón acompaña la actividad y en las pares hace una sorpresa.
 * Recuerda la última de cada una para no repetirla. numero cuenta las sesiones y va cambiando el fondo.
 */
data class Turno(
    val ciclo: Long,
    val sesion: Int,
    val numero: Int,
    val compania: Pose?,
    val sorpresa: Pose?,
)

private val Sorpresas = listOf(
    Pose.DE_PASEO, Pose.MUSICA, Pose.SE_ASOMA, Pose.MARIPOSA,
    Pose.MIRA_EL_CIELO, Pose.JUEGA, Pose.PANZA_ARRIBA, Pose.CURIOSO,
)
private val DeDia = listOf(Fondo.NUBES, Fondo.HOJAS, Fondo.PAJARITOS, Fondo.LLUVIA)
private val DeNoche =
    listOf(Fondo.ESTRELLAS_FUGACES, Fondo.LUCIERNAGAS, Fondo.NUBES, Fondo.HOJAS, Fondo.LLUVIA)

/** Si la sesión sigue siendo la misma, nada cambia, salvo que Ramón se ponga una ropa que estorbe. */
fun Turno?.para(ciclo: Long, sesion: Int, actividad: Actividad, conGorro: Boolean): Turno {
    val esLaMisma = this != null && this.ciclo == ciclo && this.sesion == sesion
    if (this != null && esLaMisma && pose.cabeCon(conGorro)) return this
    val numero = (this?.numero ?: 0) + if (esLaMisma) 0 else 1
    return if (sesion.esImpar) {
        Turno(ciclo, sesion, numero, companiasDe(actividad).despuesDe(this?.compania), this?.sorpresa)
    } else {
        val opciones = Sorpresas.filter { it == this?.sorpresa || it.cabeCon(conGorro) }
        val siguiente = opciones.despuesDe(this?.sorpresa)
        Turno(ciclo, sesion, numero, this?.compania, siguiente)
    }
}

val Turno.pose: Pose get() = (if (sesion.esImpar) compania else sorpresa) ?: Pose.CURIOSO

fun Turno.escena() = Escena(
    pose = pose,
    deDia = DeDia[(numero - 1).mod(DeDia.size)],
    deNoche = DeNoche[(numero - 1).mod(DeNoche.size)],
)

private val Int.esImpar: Boolean get() = this % 2 == 1

private fun companiasDe(actividad: Actividad): List<Pose> = when (actividad) {
    Actividad.LEER -> listOf(Pose.LEE, Pose.LEE_ECHADO)
    Actividad.TRABAJAR -> listOf(Pose.TRABAJA)
    Actividad.ESTUDIAR -> listOf(Pose.ESTUDIA)
}

/** Los audífonos no caben con el gorro. */
private fun Pose.cabeCon(gorro: Boolean): Boolean = !(gorro && conAudifonos)

/** Al terminar la lista vuelve a empezar. */
private fun List<Pose>.despuesDe(anterior: Pose?): Pose = this[(indexOf(anterior) + 1) % size]

interface RepositorioDeTurno {
    fun leer(): Turno?
    fun guardar(turno: Turno?)
}
