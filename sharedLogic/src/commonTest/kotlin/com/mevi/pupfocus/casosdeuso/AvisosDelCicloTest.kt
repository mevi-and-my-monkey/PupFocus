package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso.CINCO_MINUTOS_MAS
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso.HOY_YA_NO
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.faltaEn
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Con 25 y 5 minutos, la sesión 2 empieza en el minuto 30. */
class AvisosDelCicloTest {
    private val almacen = AlmacenEnMemoria()
    private val programador = ProgramadorDePrueba()
    private val control = dependenciasDePrueba(almacen, programador, BloqueoDePrueba()).control

    init {
        AjustesEnAlmacen(almacen).guardar(Ajustes(avisos = true))
    }

    private fun empezar() = control.empezar(Actividad.ESTUDIAR, 0)
    private fun minutosDeAvisos() = programador.avisos.map { it.cuando / MINUTO_MS }

    @Test
    fun alEmpezarSeProgramanTodosJuntos() {
        empezar()
        assertEquals(listOf<Long>(25, 29, 30, 55, 59, 60, 85, 89, 90, 115, 130), minutosDeAvisos())
    }

    @Test
    fun laPausaLosCancelaYAlContinuarSeRecorren() {
        empezar()
        control.pausarOContinuar(10 * MINUTO_MS)
        assertTrue(programador.avisos.isEmpty())
        control.reprogramarAvisos(20 * MINUTO_MS)
        assertTrue(programador.avisos.isEmpty())
        control.pausarOContinuar(40 * MINUTO_MS)
        assertEquals(listOf<Long>(55, 59, 60), minutosDeAvisos().take(3))
    }

    @Test
    fun laPausaDeCincoMinutosAvisaYSigueSola() {
        empezar()
        control.pausarUnRato(2 * MINUTO_MS)
        assertEquals(listOf<Long>(7, 30, 34, 35), minutosDeAvisos().take(4))
        assertEquals("¡A concentrarse!", programador.avisos.first().titulo)
        assertEquals("Ya terminó la pausa. Sigue tu sesión 1 de 4.", programador.avisos.first().texto)
        assertEquals(23 * MINUTO_MS, control.enCurso(6 * MINUTO_MS)?.faltaEn(6 * MINUTO_MS))
        assertEquals(20 * MINUTO_MS, control.enCurso(10 * MINUTO_MS)?.faltaEn(10 * MINUTO_MS))
        control.reprogramarAvisos(10 * MINUTO_MS)
        assertEquals(listOf<Long>(30, 34, 35), minutosDeAvisos().take(3))
    }

    @Test
    fun laPausaDeCincoMinutosSePuedeTerminarAntes() {
        empezar()
        control.pausarUnRato(10 * MINUTO_MS)
        control.pausarOContinuar(11 * MINUTO_MS)
        assertEquals(15 * MINUTO_MS, control.enCurso(11 * MINUTO_MS)?.faltaEn(11 * MINUTO_MS))
        assertEquals(listOf<Long>(26, 30, 31), minutosDeAvisos().take(3))
    }

    @Test
    fun terminarLaSesionLosCancela() {
        empezar()
        control.terminar(3 * MINUTO_MS)
        assertTrue(programador.avisos.isEmpty())
    }

    @Test
    fun cincoMinutosMasVuelveAlDescansoYRecorreElResto() {
        empezar()
        control.responder(CINCO_MINUTOS_MAS, avisoDe = 30 * MINUTO_MS, ahora = 32 * MINUTO_MS)
        val ciclo = assertNotNull(control.enCurso(32 * MINUTO_MS))
        assertEquals(Fase.CORTO, ciclo.tramoEn(32 * MINUTO_MS)?.fase)
        assertEquals(5 * MINUTO_MS, ciclo.faltaEn(32 * MINUTO_MS))
        assertEquals(2, ciclo.tramoEn(37 * MINUTO_MS)?.sesion)
        assertEquals(25 * MINUTO_MS, ciclo.faltaEn(37 * MINUTO_MS))
        assertEquals(listOf<Long>(36, 37, 62), minutosDeAvisos().take(3))
    }

    @Test
    fun cincoMinutosMasDeUnAvisoViejoNoHaceNada() {
        empezar()
        control.responder(CINCO_MINUTOS_MAS, avisoDe = 30 * MINUTO_MS, ahora = 61 * MINUTO_MS)
        assertEquals(3, control.enCurso(61 * MINUTO_MS)?.tramoEn(61 * MINUTO_MS)?.sesion)
        assertEquals(24 * MINUTO_MS, control.enCurso(61 * MINUTO_MS)?.faltaEn(61 * MINUTO_MS))
    }

    @Test
    fun hoyYaNoCancelaElPlan() {
        empezar()
        control.responder(HOY_YA_NO, avisoDe = 30 * MINUTO_MS, ahora = 31 * MINUTO_MS)
        assertNull(control.enCurso(31 * MINUTO_MS))
        assertTrue(programador.avisos.isEmpty())
    }

    @Test
    fun alReiniciarElTelefonoSoloVuelvenLosQueFaltan() {
        empezar()
        control.reprogramarAvisos(56 * MINUTO_MS)
        assertEquals(listOf<Long>(59, 60, 85, 89, 90, 115, 130), minutosDeAvisos())
    }
}
