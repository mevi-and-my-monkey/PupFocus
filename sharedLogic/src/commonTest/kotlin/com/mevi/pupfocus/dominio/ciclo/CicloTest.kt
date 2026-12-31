package com.mevi.pupfocus.dominio.ciclo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class CicloTest {
    private val inicio = 1_000_000L
    private val ciclo = Ciclo(planCiclo(inicio, 25, 5, 15, 4), sesiones = 4, actividad = Actividad.LEER)

    private fun min(minutos: Int) = inicio + minutos * MINUTO_MS

    @Test
    fun enPausaElTiempoNoAvanza() {
        val pausado = ciclo.pausar(min(10))
        assertEquals(15 * MINUTO_MS, pausado.faltaEn(min(10)))
        assertEquals(15 * MINUTO_MS, pausado.faltaEn(min(500)))
        assertEquals(pausado, pausado.pausar(min(20)))
    }

    @Test
    fun alContinuarFaltaLoMismoQueAlPausar() {
        val sigue = ciclo.pausar(min(10)).continuar(min(500))
        assertFalse(sigue.enPausa)
        assertEquals(15 * MINUTO_MS, sigue.faltaEn(min(500)))
        assertEquals(min(500 + 120), sigue.plan.last().fin)
    }

    @Test
    fun reiniciarRepiteSoloLaSesionActual() {
        val segunda = ciclo.reiniciarTramo(min(40))
        assertEquals(2, segunda.tramoEn(min(40))?.sesion)
        assertEquals(25 * MINUTO_MS, segunda.faltaEn(min(40)))
        assertEquals(min(40 + 100), segunda.plan.last().fin)
    }

    @Test
    fun reiniciarEnPausaVuelveAContarDesdeElPrincipio() {
        val reiniciado = ciclo.pausar(min(10)).reiniciarTramo(min(30))
        assertFalse(reiniciado.enPausa)
        assertEquals(25 * MINUTO_MS, reiniciado.faltaEn(min(30)))
    }

    @Test
    fun saltarElDescansoEmpiezaLaSiguienteSesion() {
        val saltado = ciclo.saltarTramo(min(26))
        assertEquals(Tramo(Fase.FOCO, 2, min(26), min(51)), saltado.tramoEn(min(26)))
    }

    @Test
    fun alAcabarElDescansoLargoNoHayTramo() {
        assertNull(ciclo.tramoEn(min(130)))
        assertEquals(0, ciclo.faltaEn(min(130)))
        assertEquals(ciclo, ciclo.pausar(min(130)))
    }

    @Test
    fun siElRelojSeAtrasaNoFaltaMasDeUnaSesion() {
        assertEquals(25 * MINUTO_MS, ciclo.faltaEn(inicio - 60 * MINUTO_MS))
    }

    @Test
    fun laPausaConHoraDeFinSigueSolaDesdeEsaHora() {
        val pausado = ciclo.pausar(min(10), minutos = 5)
        assertEquals(pausado, pausado.alDia(min(14)))
        assertEquals(15 * MINUTO_MS, pausado.faltaEn(min(14)))
        val sigue = pausado.alDia(min(18))
        assertFalse(sigue.enPausa)
        assertNull(sigue.pausaHasta)
        assertEquals(12 * MINUTO_MS, sigue.faltaEn(min(18)))
    }
}
