package com.mevi.pupfocus.presentacion.ajustes

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.casosdeuso.BloqueoDePrueba
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.dominio.ajustes.Medida
import com.mevi.pupfocus.dominio.avisos.Sonido
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PresentadorAjustesTest {
    private val programador = ProgramadorDePrueba()
    private val almacen = AlmacenEnMemoria()
    private val app = dependenciasDePrueba(almacen, programador, BloqueoDePrueba())
    private val ajustes = app.ajustes

    private fun estado(permitidos: Boolean = true, deNoche: Boolean = false) = ajustes.estado(permitidos, deNoche)
    private fun de(medida: Medida) = estado().medidas.single { it.medida == medida }

    @Test
    fun empiezaConLosValoresDelDiseno() {
        assertEquals(
            listOf(
                "Concentración" to "25 min", "Descanso corto" to "5 min",
                "Descanso largo" to "15 min", "Sesiones por ciclo" to "4",
            ),
            estado().medidas.map { it.nombre to it.texto },
        )
        assertTrue(estado().empiezaSolo && estado().ladridos && estado().sigueAlTelefono)
    }

    @Test
    fun cadaMedidaTieneSusLimites() {
        val limites = mapOf(
            Medida.FOCO to ("5 min" to "90 min"), Medida.CORTO to ("1 min" to "30 min"),
            Medida.LARGO to ("5 min" to "60 min"), Medida.SESIONES to ("2" to "8"),
        )
        limites.forEach { (medida, extremos) ->
            repeat(40) { ajustes.restar(medida) }
            assertEquals(extremos.first, de(medida).texto)
            assertFalse(de(medida).puedeRestar)
            repeat(40) { ajustes.sumar(medida) }
            assertEquals(extremos.second, de(medida).texto)
            assertFalse(de(medida).puedeSumar)
        }
    }

    @Test
    fun elMinutoVaEnSingularAlHablar() {
        repeat(4) { ajustes.restar(Medida.CORTO) }
        assertEquals("1 minuto", de(Medida.CORTO).hablado)
    }

    @Test
    fun losMinutosNuevosSeUsanHastaVolverAEmpezar() {
        app.control.empezar(Actividad.LEER, 0)
        ajustes.sumar(Medida.FOCO)
        assertEquals(25 * MINUTO_MS, app.control.enCurso(0)?.plan?.first()?.fin)
        app.control.terminar(0)
        app.control.empezar(Actividad.LEER, 0)
        assertEquals(30 * MINUTO_MS, app.control.enCurso(0)?.plan?.first()?.fin)
    }

    @Test
    fun losAvisosSePrendenYSeApaganConLaSesionEnCurso() {
        app.control.empezar(Actividad.LEER, 0)
        assertTrue(programador.avisos.isEmpty())
        ajustes.avisar(true, ahora = 0)
        assertEquals(11, programador.avisos.size)
        assertTrue(estado().avisos)
        assertFalse(estado(permitidos = false).avisos)
        ajustes.avisar(false, ahora = 0)
        assertTrue(programador.avisos.isEmpty())
    }

    @Test
    fun sinLadridosLosAvisosLleganSinSonido() {
        ajustes.avisar(true, ahora = 0)
        app.control.empezar(Actividad.LEER, 0)
        ajustes.ladrar(false, ahora = 0)
        assertEquals(setOf(Sonido.NINGUNO), programador.avisos.map { it.sonido }.toSet())
        ajustes.ladrar(true, ahora = 0)
        assertFalse(programador.avisos.any { it.sonido == Sonido.NINGUNO })
    }

    @Test
    fun elModoNocheSigueAlTelefonoHastaQueSeCambia() {
        assertTrue(estado(deNoche = true).modoNoche)
        assertFalse(estado(deNoche = false).modoNoche)
        ajustes.ponerModoNoche(true, telefonoDeNoche = false)
        assertTrue(estado(deNoche = false).modoNoche)
        assertFalse(estado().sigueAlTelefono)
        ajustes.ponerModoNoche(false, telefonoDeNoche = false)
        assertTrue(estado().sigueAlTelefono)
    }

    @Test
    fun todoQuedaGuardado() {
        ajustes.empezarSolo(false)
        ajustes.ladrar(false, ahora = 0)
        ajustes.ponerModoNoche(true, telefonoDeNoche = false)
        ajustes.sumar(Medida.SESIONES)
        assertEquals(estado(), dependenciasDePrueba(almacen, programador, BloqueoDePrueba()).ajustes.estado(true, false))
        assertFalse(estado().empiezaSolo || estado().ladridos)
    }
}
