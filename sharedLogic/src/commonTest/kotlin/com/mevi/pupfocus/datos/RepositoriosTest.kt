package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.planCiclo
import com.mevi.pupfocus.dominio.escena.Pose
import com.mevi.pupfocus.dominio.escena.Turno
import com.mevi.pupfocus.dominio.premios.Prenda
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.rincon.Rincon
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RepositoriosTest {
    private val almacen = AlmacenEnMemoria()
    private val ciclos = CicloEnAlmacen(almacen)
    private val ajustes = AjustesEnAlmacen(almacen)

    @Test
    fun elCicloSeGuardaCompletoYSeBorra() {
        val ciclo = Ciclo(planCiclo(5, 25, 5, 15, 4), 4, Actividad.TRABAJAR, pausadoEn = 99, pausaHasta = 120, vistoHasta = 80, empezo = 3)
        ciclos.guardar(ciclo)
        assertEquals(ciclo, ciclos.leer())
        ciclos.guardar(null)
        assertNull(ciclos.leer())
    }

    @Test
    fun elTurnoDeLaEscenaSeGuarda() {
        val turnos = TurnoEnAlmacen(almacen)
        assertNull(turnos.leer())
        val turno = Turno(ciclo = 5, sesion = 2, numero = 7, compania = Pose.LEE, sorpresa = null)
        turnos.guardar(turno)
        assertEquals(turno, turnos.leer())
        almacen.valores["turno"] = "{roto"
        assertNull(turnos.leer())
    }

    @Test
    fun losAjustesEmpiezanConLosDeFabrica() {
        assertEquals(Ajustes(25, 5, 15, 4), ajustes.leer())
        ajustes.guardar(Ajustes(foco = 50))
        assertEquals(50, ajustes.leer().foco)
    }

    @Test
    fun siLoGuardadoNoSeEntiendeNoSeCierraLaApp() {
        almacen.valores["ciclo"] = "{roto"
        almacen.valores["ajustes"] = "{}"
        assertNull(ciclos.leer())
        assertEquals(Ajustes(), ajustes.leer())
        almacen.valores["ciclo"] = """{"actividad":"BAILAR","sesiones":4,"plan":[]}"""
        assertNull(ciclos.leer())
    }

    @Test
    fun unCicloGuardadoAntesDeAnotarSesionesCuentaDesdeSuInicio() {
        almacen.valores["ciclo"] = """{"actividad":"LEER","sesiones":1,"plan":[
            {"fase":"FOCO","sesion":1,"inicio":7,"fin":9}]}"""
        assertEquals(7, ciclos.leer()?.vistoHasta)
    }

    @Test
    fun lasSesionesYLaRachaSeGuardan() {
        val hechas = listOf(true, false, null).mapIndexed { i, cuenta ->
            SesionHecha("$i", Actividad.LEER, 0, 25 * 60_000, 25, cuenta, cierraCiclo = i == 2)
        }
        SesionesEnAlmacen(almacen).guardar(hechas)
        assertEquals(hechas, SesionesEnAlmacen(almacen).leer())
        assertEquals(Racha(0, 0), RachaEnAlmacen(almacen).leer())
        RachaEnAlmacen(almacen).guardar(Racha(3, 20_000))
        assertEquals(Racha(3, 20_000), RachaEnAlmacen(almacen).leer())
    }

    @Test
    fun elRinconSeGuardaYEmpiezaConPaliacate() {
        assertEquals(setOf(Prenda.PALIACATE), RinconEnAlmacen(almacen).leer().ropa)
        val rincon = Rincon(quitados = setOf("tapete"), ropa = setOf(Prenda.GORRO, Prenda.CAPA))
        RinconEnAlmacen(almacen).guardar(rincon)
        assertEquals(rincon, RinconEnAlmacen(almacen).leer())
    }

    @Test
    fun loGuardadoAntesDeEstaVersionSigueSirviendo() {
        almacen.valores["racha"] = """{"dias":4,"ultimoDia":9}"""
        almacen.valores["sesiones"] =
            """[{"id":"1","actividad":"LEER","inicio":1,"fin":2,"minutos":25,"cuenta":true}]"""
        assertEquals(4, RachaEnAlmacen(almacen).leer().mejor)
        assertEquals(false, SesionesEnAlmacen(almacen).leer().single().cierraCiclo)
    }
}
