package com.mevi.pupfocus.dominio.avisos

import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.planCiclo
import com.mevi.pupfocus.dominio.ciclo.recorrer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AvisosTest {
    private val plan = planCiclo(inicio = 0, foco = 25, corto = 5, largo = 15, ciclo = 4)

    @Test
    fun cuatroSesionesTienen11AvisosEnOrden() {
        val avisos = avisosDe(plan, ciclo = 4, ahora = 0)
        assertEquals(11, avisos.size)
        assertEquals(avisos.sortedBy { it.cuando }, avisos)
    }

    @Test
    fun soloElAvisoDeSesionLlevaBotones() {
        avisosDe(plan, ciclo = 4, ahora = 0).forEach { aviso ->
            val esperados = if (aviso.titulo == "¡A concentrarse!") listOf("5 minutos más", "Hoy ya no") else emptyList()
            assertEquals(esperados, aviso.acciones.map { it.texto })
        }
    }

    @Test
    fun ochoSesionesTienen23Avisos() {
        assertEquals(23, avisosDe(planCiclo(0, 25, 5, 15, 8), ciclo = 8, ahora = 0).size)
    }

    @Test
    fun alContinuarNoVuelvenLosAvisosQueYaPasaron() {
        val ahora = 60 * MINUTO_MS
        val recorrido = recorrer(plan, pausadoEn = 40 * MINUTO_MS, ahora = ahora)
        val avisos = avisosDe(recorrido, ciclo = 4, ahora = ahora)
        assertTrue(avisos.all { it.cuando > ahora })
        assertEquals("¡Lo lograste!", avisos.first().titulo)
        assertEquals(75 * MINUTO_MS, avisos.first().cuando)
    }

    @Test
    fun unDescansoDeUnMinutoHablaEnSingularYNoAvisaDosVeces() {
        val avisos = avisosDe(planCiclo(0, 25, 1, 15, 2), ciclo = 2, ahora = 0)
        assertEquals("Ramón ya se echó a descansar. Tienes 1 minuto.", avisos.first().texto)
        assertTrue(avisos.none { it.sonido == Sonido.UN_MINUTO })
    }
}
