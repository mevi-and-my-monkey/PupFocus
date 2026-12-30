package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.datos.CicloEnAlmacen
import com.mevi.pupfocus.datos.RachaEnAlmacen
import com.mevi.pupfocus.datos.SesionesEnAlmacen
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso.CINCO_MINUTOS_MAS
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso.HOY_YA_NO
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Las sesiones terminan en los minutos 25, 55, 85 y 115. Aquí cada día dura 1000 minutos. */
class RegistroDeSesionesTest {
    private val almacen = AlmacenEnMemoria()
    private val ciclos = CicloEnAlmacen(almacen)
    private val sesiones = SesionesEnAlmacen(almacen)
    private val registro = RegistroDeSesiones(ciclos, sesiones, RachaEnAlmacen(almacen)) { it / (1_000 * MINUTO_MS) }
    private val control = ControlDelCiclo(ciclos, AjustesEnAlmacen(almacen), registro, ProgramadorDePrueba(), BloqueoDePrueba())

    private fun empezar(minuto: Int = 0) = control.empezar(Actividad.LEER, minuto * MINUTO_MS)
    private fun mirar(minuto: Int) = registro.ponerAlDia(minuto * MINUTO_MS)
    private fun racha(minuto: Int) = registro.diasDeRacha(minuto * MINUTO_MS)

    @Test
    fun unaSolaCuentaSinPreguntarYSeAnotaUnaVez() {
        empezar()
        assertTrue(mirar(24).isEmpty())
        val hecha = mirar(26).single()
        assertEquals(true, hecha.cuenta)
        assertEquals(25, hecha.minutos)
        assertEquals(Actividad.LEER, hecha.actividad)
        assertTrue(mirar(27).isEmpty())
        assertEquals(1, registro.contadas())
    }

    @Test
    fun abrirLaAppEntreSesionesEvitaLaPregunta() {
        empezar()
        listOf(30, 60, 90, 116).forEach { mirar(it) }
        assertTrue(registro.porConfirmar().isEmpty())
        assertEquals(4, registro.contadas())
        assertEquals(listOf(false, false, false, true), registro.hechas().map { it.cierraCiclo })
    }

    @Test
    fun conDosPreguntaYLasDesmarcadasNoCuentanPeroLaRachaSigue() {
        empezar()
        mirar(60)
        val (primera, segunda) = registro.porConfirmar()
        assertEquals(0, registro.contadas())
        assertEquals(1, racha(60))
        registro.confirmar(setOf(segunda.id))
        assertEquals(1, registro.contadas())
        assertEquals(false, sesiones.leer().first { it.id == primera.id }.cuenta)
        assertTrue(registro.porConfirmar().isEmpty())
        assertEquals(1, racha(60))
    }

    @Test
    fun unCicloEnteroSinAbrirLaAppNoSePierde() {
        empezar()
        mirar(500)
        assertEquals(4, registro.porConfirmar().size)
        empezar(500)
        assertEquals(4, sesiones.leer().size)
    }

    @Test
    fun cambiarElPlanNoPierdeLasQueYaTerminaron() {
        empezar()
        control.responder(CINCO_MINUTOS_MAS, avisoDe = 60 * MINUTO_MS, ahora = 61 * MINUTO_MS)
        assertEquals(2, registro.porConfirmar().size)
        control.responder(HOY_YA_NO, avisoDe = 66 * MINUTO_MS, ahora = 92 * MINUTO_MS)
        assertEquals(3, sesiones.leer().size)
        assertEquals(1, registro.contadas())
    }

    @Test
    fun laSesionIncompletaNoCuenta() {
        empezar()
        control.terminar(24 * MINUTO_MS)
        mirar(200)
        assertTrue(sesiones.leer().isEmpty())
        assertEquals(0, racha(200))
    }

    @Test
    fun trasUnaPausaSeAnotaALaHoraEnQueDeVerdadTermino() {
        empezar()
        control.pausarUnRato(10 * MINUTO_MS)
        assertTrue(mirar(29).isEmpty())
        assertEquals(30 * MINUTO_MS, mirar(31).single().fin)
    }

    @Test
    fun laRachaSubeUnaVezPorDiaYSePierdeSinSesiones() {
        empezar()
        listOf(30, 60).forEach { mirar(it) }
        assertEquals(1, racha(60))
        empezar(1_000)
        mirar(1_026)
        assertEquals(2, racha(1_026))
        assertEquals(2, racha(2_500))
        assertEquals(0, racha(3_500))
    }
}
