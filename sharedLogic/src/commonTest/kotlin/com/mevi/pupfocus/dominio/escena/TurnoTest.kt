package com.mevi.pupfocus.dominio.escena

import com.mevi.pupfocus.dominio.ciclo.Actividad
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TurnoTest {
    /** Varios ciclos seguidos de cuatro sesiones. */
    private fun turnos(actividad: Actividad, ciclos: Int, conGorro: Boolean = false): List<Turno> {
        var turno: Turno? = null
        return (0 until ciclos * 4).map { n ->
            turno.para(ciclo = n / 4L, sesion = n % 4 + 1, actividad = actividad, conGorro = conGorro).also { turno = it }
        }
    }

    @Test
    fun enLasImparesAcompanaLaActividad() {
        fun impares(actividad: Actividad) = turnos(actividad, 2).filter { it.sesion % 2 == 1 }.map { it.pose }
        assertEquals(listOf(Pose.LEE, Pose.LEE_ECHADO, Pose.LEE, Pose.LEE_ECHADO), impares(Actividad.LEER))
        assertEquals(setOf(Pose.TRABAJA), impares(Actividad.TRABAJAR).toSet())
        assertEquals(setOf(Pose.ESTUDIA), impares(Actividad.ESTUDIAR).toSet())
    }

    @Test
    fun lasSorpresasSalenTodasAntesDeRepetirse() {
        val pares = turnos(Actividad.ESTUDIAR, 8).filter { it.sesion % 2 == 0 }.map { it.pose }
        assertEquals(8, pares.take(8).toSet().size)
        assertEquals(pares.take(8), pares.drop(8))
    }

    @Test
    fun entreTodasSalenLasDocePoses() {
        val salen = Actividad.entries.flatMap { turnos(it, 4) }.map { it.pose }.toSet()
        assertEquals(Pose.entries.toSet(), salen)
    }

    @Test
    fun conGorroNoLeTocanLosAudifonos() {
        val poses = turnos(Actividad.ESTUDIAR, 8, conGorro = true).map { it.pose }
        assertTrue(poses.none { it.conAudifonos })
        poses.filterIndexed { i, _ -> i % 2 == 1 }.zipWithNext { una, otra -> assertNotEquals(una, otra) }
    }

    @Test
    fun siSePoneElGorroAMediaSesionSoloCambiaSiEstorba() {
        val conMusica = Turno(1, 2, 5, Pose.LEE, Pose.MUSICA)
        val conGorro = conMusica.para(1, 2, Actividad.LEER, conGorro = true)
        assertEquals(Pose.SE_ASOMA, conGorro.pose)
        assertEquals(conMusica.escena().deDia, conGorro.escena().deDia)
        assertEquals(conGorro, conGorro.para(1, 2, Actividad.LEER, conGorro = false))
    }

    @Test
    fun elFondoCambiaEnCadaSesionSegunLaHora() {
        val escenas = turnos(Actividad.LEER, 5).map { it.escena() }
        escenas.zipWithNext { una, otra ->
            assertNotEquals(una.deDia, otra.deDia)
            assertNotEquals(una.deNoche, otra.deNoche)
        }
        assertTrue(escenas.none { it.deDia == Fondo.ESTRELLAS_FUGACES || it.deDia == Fondo.LUCIERNAGAS })
        assertTrue(escenas.none { it.deNoche == Fondo.PAJARITOS })
        assertEquals(Fondo.entries.toSet(), escenas.flatMap { listOf(it.deDia, it.deNoche) }.toSet())
    }
}
