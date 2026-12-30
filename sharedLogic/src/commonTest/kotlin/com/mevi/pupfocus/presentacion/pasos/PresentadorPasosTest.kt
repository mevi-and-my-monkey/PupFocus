package com.mevi.pupfocus.presentacion.pasos

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.casosdeuso.BloqueoDePrueba
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.presentacion.inicio.EstadoConcentracion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PresentadorPasosTest {
    private val almacen = AlmacenEnMemoria()
    private var app = abrir()
    private val pasos get() = app.pasos

    private fun abrir() = dependenciasDePrueba(almacen, ProgramadorDePrueba(), BloqueoDePrueba())

    private fun saludo(): String {
        app.inicio.responderPermiso(quiereAvisos = false, ahora = 0)
        return assertIs<EstadoConcentracion>(app.inicio.estado(0)).saludo
    }

    @Test
    fun seAvanzaYSeRegresaSinSalirse() {
        pasos.regresar()
        assertEquals(Paso.BIENVENIDA, pasos.estado().paso)
        val vistos = List(4) { pasos.siguiente().let { pasos.estado().paso } }
        assertEquals(listOf(Paso.RAMON, Paso.TIEMPO, Paso.CASA, Paso.CASA), vistos)
        pasos.regresar()
        assertEquals(Paso.TIEMPO, pasos.estado().paso)
    }

    @Test
    fun losTextosSonLosDelDiseno() {
        val estado = pasos.estado()
        assertEquals(
            "Trabajas 25 minutos y descansas 5. Después de cuatro sesiones viene un descanso largo.",
            estado.explicacionDelTiempo,
        )
        assertEquals(listOf("5", "5", "5", "15"), estado.tramos.map { it.descanso })
        assertEquals(listOf("tapete", "cuadro", "planta", "lampara", "cojin"), estado.casa.detras)
    }

    @Test
    fun soloSeVenLaPrimeraVezYRamonAprendeElNombre() {
        assertFalse(pasos.estado().terminados)
        pasos.listo("  Ana   María ")
        app = abrir()
        assertTrue(pasos.estado().terminados)
        assertEquals("A concentrarse, Ana María", saludo())
    }

    @Test
    fun sinNombreTambienSePuede() {
        pasos.saltar()
        assertTrue(pasos.estado().terminados)
        assertEquals("A concentrarse", saludo())
    }

    @Test
    fun unNombreMuyLargoSeCorta() {
        pasos.listo("a".repeat(80))
        assertEquals("A concentrarse, " + "a".repeat(30), saludo())
    }
}
