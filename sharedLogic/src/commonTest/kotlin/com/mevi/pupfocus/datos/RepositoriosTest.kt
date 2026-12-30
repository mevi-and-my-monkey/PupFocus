package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.planCiclo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RepositoriosTest {
    private val almacen = AlmacenEnMemoria()
    private val ciclos = CicloEnAlmacen(almacen)
    private val ajustes = AjustesEnAlmacen(almacen)

    @Test
    fun elCicloSeGuardaCompletoYSeBorra() {
        val ciclo = Ciclo(planCiclo(5, 25, 5, 15, 4), 4, Actividad.TRABAJAR, pausadoEn = 99)
        ciclos.guardar(ciclo)
        assertEquals(ciclo, ciclos.leer())
        ciclos.guardar(null)
        assertNull(ciclos.leer())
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
}
