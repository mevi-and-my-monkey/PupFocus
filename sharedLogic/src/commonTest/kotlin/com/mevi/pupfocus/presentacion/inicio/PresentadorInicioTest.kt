package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.casosdeuso.BloqueoDePrueba
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.escena.Pose
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PresentadorInicioTest {
    private val almacen = AlmacenEnMemoria()
    private val programador = ProgramadorDePrueba()
    private var inicio = dependenciasDePrueba(almacen, programador, BloqueoDePrueba()).inicio

    init {
        responderAntes(avisos = false)
    }

    private fun responderAntes(avisos: Boolean?) = AjustesEnAlmacen(almacen).guardar(Ajustes(avisos = avisos))

    /** Como abrir la app otra vez: todo se arma de nuevo con lo guardado. */
    private fun cerrarYAbrir() {
        inicio = dependenciasDePrueba(almacen, programador, BloqueoDePrueba()).inicio
    }

    private fun antes(ahora: Long) = assertIs<EstadoAntesDeEmpezar>(inicio.estado(ahora))
    private fun enCurso(ahora: Long) = assertIs<EstadoConcentracion>(inicio.estado(ahora))

    @Test
    fun antesDeEmpezarUsaLosTextosDelDiseno() {
        val estado = antes(0)
        assertEquals(listOf("Estudiar", "Trabajar", "Leer"), estado.actividades.map { it.nombre })
        assertEquals("4 sesiones con descansos de 5 min.", estado.resumen)
        assertEquals(115 * MINUTO_MS, estado.terminaEn)
    }

    @Test
    fun laUnaVaEnSingular() {
        assertEquals("Terminas a las ", terminasA("11:36"))
        assertEquals("Terminas a la ", terminasA("1:05 p.m."))
        assertEquals("Terminas a la ", terminasA("01:05"))
    }

    @Test
    fun alCerrarYVolverElTiempoEsCorrecto() {
        inicio.empezar(0)
        cerrarYAbrir()
        assertEquals("17:47", enCurso(25 * MINUTO_MS - 1_067_000).tiempo.texto)
        assertEquals("03:00", assertIs<EstadoDescansoCorto>(inicio.estado(27 * MINUTO_MS)).tiempo.texto)
        antes(130 * MINUTO_MS)
    }

    @Test
    fun laPausaSobreviveAlCerrarLaApp() {
        inicio.empezar(0)
        inicio.pausarOContinuar(10 * MINUTO_MS)
        cerrarYAbrir()
        assertTrue(enCurso(300 * MINUTO_MS).enPausa)
        assertEquals("15:00", enCurso(300 * MINUTO_MS).tiempo.texto)
        inicio.pausarOContinuar(300 * MINUTO_MS)
        assertFalse(enCurso(300 * MINUTO_MS).enPausa)
        assertEquals("14:00", enCurso(301 * MINUTO_MS).tiempo.texto)
    }

    @Test
    fun diceEnQueSesionVaYSiEstaEnPausa() {
        inicio.empezar(0)
        assertEquals("Sesión 1 de 4", enCurso(0).sesion)
        assertEquals("Sesión 2 de 4", enCurso(31 * MINUTO_MS).sesion)
        inicio.pausarOContinuar(31 * MINUTO_MS)
        assertEquals("Sesión 2 de 4, en pausa", enCurso(40 * MINUTO_MS).sesion)
        assertNull(enCurso(40 * MINUTO_MS).sigueEn)
    }

    @Test
    fun laEscenaNoCambiaEnTodaLaSesionYSiEnLaSiguiente() {
        inicio.elegir(Actividad.LEER)
        inicio.empezar(0)
        val primera = enCurso(0).escena
        assertEquals(Pose.LEE, primera.pose)
        inicio.pausarOContinuar(10 * MINUTO_MS)
        assertEquals(primera, enCurso(15 * MINUTO_MS).escena)
        inicio.pausarOContinuar(20 * MINUTO_MS)
        cerrarYAbrir()
        assertEquals(primera, enCurso(21 * MINUTO_MS).escena)
        inicio.reiniciar(22 * MINUTO_MS)
        assertEquals(primera, enCurso(23 * MINUTO_MS).escena)
        val segunda = enCurso(53 * MINUTO_MS).escena
        assertEquals(Pose.DE_PASEO, segunda.pose)
        assertNotEquals(primera.deDia, segunda.deDia)
    }

    @Test
    fun alTerminarAntesYEmpezarOtraVezCambiaLaEscena() {
        inicio.elegir(Actividad.LEER)
        inicio.empezar(0)
        val primera = enCurso(0).escena
        inicio.terminar(MINUTO_MS)
        inicio.empezar(2 * MINUTO_MS)
        val otra = enCurso(2 * MINUTO_MS).escena
        assertEquals(Pose.LEE_ECHADO, otra.pose)
        assertNotEquals(primera.deDia, otra.deDia)
    }

    @Test
    fun laPausaCortaCuentaLoQueFaltaYSigueSola() {
        inicio.empezar(0)
        inicio.pausarUnRato(10 * MINUTO_MS + 300)
        val pausa = enCurso(10 * MINUTO_MS + 28_300)
        assertEquals("Sigue sola en 04:32", pausa.sigueEn?.texto)
        assertEquals("Sigue sola. Faltan 4 minutos y 32 segundos", pausa.sigueEn?.hablado)
        assertEquals("15:00", pausa.tiempo.texto)
        assertEquals(800, inicio.esperaHastaElCambio(10 * MINUTO_MS + 28_500))
        val sigue = enCurso(15 * MINUTO_MS + 300)
        assertEquals("Sesión 1 de 4", sigue.sesion)
        assertNull(sigue.sigueEn)
    }

    @Test
    fun losMinutosSeGuardanYTienenLimites() {
        inicio.sumarMinutos()
        cerrarYAbrir()
        assertEquals(30, antes(0).minutos)
        repeat(30) { inicio.sumarMinutos() }
        assertEquals(90, antes(0).minutos)
        assertFalse(antes(0).puedeSumar)
        repeat(30) { inicio.restarMinutos() }
        assertEquals(5, antes(0).minutos)
        assertFalse(antes(0).puedeRestar)
    }

    @Test
    fun seEligeLaActividad() {
        inicio.elegir(Actividad.LEER)
        assertEquals("Leer", antes(0).actividades.single { it.elegida }.nombre)
    }

    @Test
    fun laPrimeraVezPreguntaPorLosAvisosYDespuesYaNo() {
        responderAntes(avisos = null)
        inicio.empezar(0)
        assertEquals(EstadoPermisoDeAvisos, inicio.estado(0))
        inicio.responderPermiso(quiereAvisos = true, ahora = 5_000)
        assertEquals("25:00", enCurso(5_000).tiempo.texto)
        assertEquals(11, programador.avisos.size)
        inicio.terminar(6_000)
        cerrarYAbrir()
        inicio.empezar(7_000)
        enCurso(7_000)
    }

    @Test
    fun conAhoraNoEmpiezaSinAvisos() {
        responderAntes(avisos = null)
        inicio.empezar(0)
        inicio.responderPermiso(quiereAvisos = false, ahora = 0)
        enCurso(0)
        assertTrue(programador.avisos.isEmpty())
    }

    @Test
    fun laPantallaDespiertaJustoCuandoCambiaElTexto() {
        assertEquals(40_000, inicio.esperaHastaElCambio(20_000))
        inicio.empezar(0)
        assertEquals(1_000, inicio.esperaHastaElCambio(0))
        assertEquals(700, inicio.esperaHastaElCambio(300))
        assertEquals("25:00", enCurso(999).tiempo.texto)
        assertEquals("24:59", enCurso(1_000).tiempo.texto)
    }
}
