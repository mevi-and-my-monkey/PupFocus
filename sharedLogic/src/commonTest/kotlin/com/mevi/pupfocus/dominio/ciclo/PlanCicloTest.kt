package com.mevi.pupfocus.dominio.ciclo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlanCicloTest {
    private val plan = planCiclo(inicio = 0, foco = 25, corto = 5, largo = 15, ciclo = 4)

    @Test
    fun elCicloDeFabricaDura130MinutosYTerminaEnDescansoLargo() {
        assertEquals(8, plan.size)
        assertEquals(130 * MINUTO_MS, plan.last().fin)
        assertEquals(Fase.LARGO, plan.last().fase)
    }

    @Test
    fun cadaTramoEmpiezaDondeTerminaElAnterior() {
        assertTrue(plan.zipWithNext().all { (a, b) -> a.fin == b.inicio })
    }

    @Test
    fun elTramoActualSaleDeLaHora() {
        assertEquals(Fase.FOCO, tramoActual(plan, 25 * MINUTO_MS - 1)?.fase)
        assertEquals(Fase.CORTO, tramoActual(plan, 25 * MINUTO_MS)?.fase)
        assertNull(tramoActual(plan, 130 * MINUTO_MS))
    }

    @Test
    fun alContinuarSeRecorreLoQueFalta() {
        val recorrido = recorrer(plan, pausadoEn = 10 * MINUTO_MS, ahora = 40 * MINUTO_MS)
        assertEquals(8, recorrido.size)
        assertEquals(55 * MINUTO_MS, recorrido.first().fin)
        assertEquals(160 * MINUTO_MS, recorrido.last().fin)
    }

    @Test
    fun alContinuarSeQuitanLosTramosTerminados() {
        val recorrido = recorrer(plan, pausadoEn = 27 * MINUTO_MS, ahora = 30 * MINUTO_MS)
        assertEquals(7, recorrido.size)
        assertEquals(Fase.CORTO, recorrido.first().fase)
    }

    @Test
    fun cuentaLasSesionesQueTerminaronSinAbrirLaApp() {
        assertEquals(listOf(1, 2), sesionesTerminadas(plan, 0, 56 * MINUTO_MS).map { it.sesion })
    }
}
