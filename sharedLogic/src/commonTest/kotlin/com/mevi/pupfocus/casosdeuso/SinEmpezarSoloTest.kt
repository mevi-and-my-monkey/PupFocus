package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.datos.SesionesEnAlmacen
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import com.mevi.pupfocus.presentacion.inicio.EstadoAntesDeEmpezar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** Con "Empezar automáticamente" apagado, el descanso empieza solo pero la siguiente sesión espera. */
class SinEmpezarSoloTest {
    private val almacen = AlmacenEnMemoria()
    private val programador = ProgramadorDePrueba()
    private val app = dependenciasDePrueba(almacen, programador, BloqueoDePrueba())
    private val control = app.control

    init {
        AjustesEnAlmacen(almacen).guardar(Ajustes(avisos = true, automatico = false))
    }

    private fun tramo(minuto: Long) = control.enCurso(minuto * MINUTO_MS)?.tramoEn(minuto * MINUTO_MS)
    private fun espera(minuto: Long) = assertIs<EstadoAntesDeEmpezar>(app.inicio.estado(minuto * MINUTO_MS))

    @Test
    fun alAcabarElDescansoEsperaYSigueConLaSesionDos() {
        control.empezar(Actividad.LEER, 0)
        assertEquals(Fase.CORTO, tramo(26)?.fase)
        assertNull(tramo(30))
        assertEquals("3 sesiones con descansos de 5 min.", espera(40).resumen)
        assertEquals("Leer", espera(40).actividades.single { it.elegida }.nombre)
        assertEquals((40 + 85) * MINUTO_MS, espera(40).terminaEn)
        app.inicio.empezar(40 * MINUTO_MS)
        assertEquals(2, tramo(41)?.sesion)
        assertEquals(1, SesionesEnAlmacen(almacen).leer().size)
    }

    @Test
    fun losAvisosLleganHastaQueRamonDespierta() {
        control.empezar(Actividad.LEER, 0)
        assertEquals(listOf<Long>(25, 29, 30), programador.avisos.map { it.cuando / MINUTO_MS })
        assertEquals("Ramón ya despertó", programador.avisos.last().titulo)
    }

    @Test
    fun saltarElDescansoEmpiezaLaSiguiente() {
        control.empezar(Actividad.LEER, 0)
        control.saltarDescanso(26 * MINUTO_MS)
        assertEquals(2, tramo(26)?.sesion)
    }

    @Test
    fun laUltimaSesionTerminaElCiclo() {
        repeat(4) { control.empezar(Actividad.LEER, it * 30 * MINUTO_MS) }
        assertEquals(4, tramo(91)?.sesion)
        assertEquals(Fase.LARGO, tramo(116)?.fase)
        assertEquals("4 sesiones con descansos de 5 min.", espera(130).resumen)
    }

    @Test
    fun antesDeLaUltimaElResumenHablaDelDescansoLargo() {
        repeat(3) { control.empezar(Actividad.LEER, it * 30 * MINUTO_MS) }
        assertEquals("1 sesión y un descanso de 15 min.", espera(90).resumen)
    }

    @Test
    fun despuesDeUnaHoraEmpiezaUnCicloNuevo() {
        control.empezar(Actividad.LEER, 0)
        assertEquals(2, control.sesionPorEmpezar(89 * MINUTO_MS))
        assertEquals(1, control.sesionPorEmpezar(90 * MINUTO_MS))
    }

    @Test
    fun siAhoraElCicloEsMasCortoTambienEmpiezaUnoNuevo() {
        repeat(3) { control.empezar(Actividad.LEER, it * 30 * MINUTO_MS) }
        AjustesEnAlmacen(almacen).guardar(Ajustes(ciclo = 2, automatico = false))
        assertEquals(1, control.sesionPorEmpezar(90 * MINUTO_MS))
    }
}
