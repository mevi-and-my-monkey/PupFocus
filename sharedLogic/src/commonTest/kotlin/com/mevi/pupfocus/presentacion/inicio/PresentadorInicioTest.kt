package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.Dependencias
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PresentadorInicioTest {
    private val almacen = AlmacenEnMemoria()
    private val programador = ProgramadorDePrueba()
    private var inicio = Dependencias(almacen, programador).inicio

    init {
        responderAntes(avisos = false)
    }

    private fun responderAntes(avisos: Boolean?) = AjustesEnAlmacen(almacen).guardar(Ajustes(avisos = avisos))

    /** Como abrir la app otra vez: todo se arma de nuevo con lo guardado. */
    private fun cerrarYAbrir() {
        inicio = Dependencias(almacen, programador).inicio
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
        assertEquals("17:47", enCurso(25 * MINUTO_MS - 1_067_000).tiempo)
        assertEquals("Descanso corto", enCurso(27 * MINUTO_MS).saludo)
        assertEquals("03:00", enCurso(27 * MINUTO_MS).tiempo)
        antes(130 * MINUTO_MS)
    }

    @Test
    fun laPausaSobreviveAlCerrarLaApp() {
        inicio.empezar(0)
        inicio.pausarOContinuar(10 * MINUTO_MS)
        cerrarYAbrir()
        assertTrue(enCurso(300 * MINUTO_MS).enPausa)
        assertEquals("15:00", enCurso(300 * MINUTO_MS).tiempo)
        inicio.pausarOContinuar(300 * MINUTO_MS)
        assertFalse(enCurso(300 * MINUTO_MS).enPausa)
        assertEquals("14:00", enCurso(301 * MINUTO_MS).tiempo)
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
    fun saltarTerminaLaSesionPeroSoloSaltaElDescansoCorto() {
        inicio.empezar(0)
        inicio.saltar(26 * MINUTO_MS)
        assertEquals("A concentrarse", enCurso(26 * MINUTO_MS).saludo)
        inicio.saltar(27 * MINUTO_MS)
        antes(27 * MINUTO_MS)
    }

    @Test
    fun laPrimeraVezPreguntaPorLosAvisosYDespuesYaNo() {
        responderAntes(avisos = null)
        inicio.empezar(0)
        assertEquals(EstadoPermisoDeAvisos, inicio.estado(0))
        inicio.responderPermiso(quiereAvisos = true, ahora = 5_000)
        assertEquals("25:00", enCurso(5_000).tiempo)
        assertEquals(11, programador.avisos.size)
        inicio.saltar(6_000)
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
        assertEquals("25:00", enCurso(999).tiempo)
        assertEquals("24:59", enCurso(1_000).tiempo)
    }
}
