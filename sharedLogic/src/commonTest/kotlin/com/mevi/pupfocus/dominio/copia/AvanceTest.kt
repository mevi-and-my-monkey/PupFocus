package com.mevi.pupfocus.dominio.copia

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.premios.Prenda
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.rincon.Rincon
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import com.mevi.pupfocus.presentacion.sesion
import kotlin.test.Test
import kotlin.test.assertEquals

class AvanceTest {
    private val calendario = Calendario { it.floorDiv(86_400_000L) }

    private fun avance(
        vararg sesiones: SesionHecha,
        nombre: String = "",
        rincon: Rincon = Rincon(),
        ajustes: Ajustes = Ajustes(),
        racha: Racha = Racha(0, 0),
    ) = Avance(Preferencias(nombre, rincon, ajustes), sesiones.toList(), racha)

    private fun juntar(telefono: Avance, nube: Avance, antes: Preferencias? = null) =
        juntar(telefono, nube, antes, calendario)

    @Test
    fun lasSesionesSeJuntanSinRepetirNiPerderNinguna() {
        val (a, b, c) = listOf(sesion(1, 0), sesion(1, 30), sesion(2, 0))
        assertEquals(listOf(a, b, c), juntar(avance(c, b), avance(a, b)).sesiones)
        assertEquals(listOf(a, b), juntar(avance(a, b), avance()).sesiones)
        assertEquals(listOf(a, b), juntar(avance(), avance(b, a)).sesiones)
    }

    @Test
    fun ganaLaSesionQueYaTieneRespuesta() {
        val sinResponder = sesion(1, 0, cuenta = null)
        val respondida = sinResponder.copy(cuenta = false)
        assertEquals(listOf(respondida), juntar(avance(sinResponder), avance(respondida)).sesiones)
        assertEquals(listOf(respondida), juntar(avance(respondida), avance(sinResponder)).sesiones)
    }

    @Test
    fun lasSesionesSinResponderNoSeSuben() {
        val respondida = sesion(1, 0)
        assertEquals(listOf(respondida), avance(respondida, sesion(1, 30, cuenta = null)).paraLaNube().sesiones)
    }

    @Test
    fun losDiasDeDosTelefonosHacenUnaSolaRacha() {
        val telefono = avance(sesion(1, 0), sesion(3, 0), racha = Racha(1, 3))
        val nube = avance(sesion(2, 0), racha = Racha(1, 2))
        assertEquals(Racha(3, 3), juntar(telefono, nube).racha)
    }

    @Test
    fun laMejorRachaNoSePierde() {
        val telefono = avance(sesion(9, 0), racha = Racha(1, 9, mejor = 4))
        val nube = avance(racha = Racha(12, 5))
        assertEquals(Racha(1, 9, mejor = 12), juntar(telefono, nube).racha)
    }

    @Test
    fun laPrimeraVezMandaLoQueYaTeniaLaCuenta() {
        val deLaCuenta = avance(nombre = "Sam", rincon = Rincon(setOf("tapete")), ajustes = Ajustes(foco = 50))
        assertEquals(deLaCuenta, juntar(avance(nombre = "Ana", ajustes = Ajustes(foco = 10)), deLaCuenta))
        assertEquals("Ana", juntar(avance(nombre = "Ana"), avance()).preferencias.nombre)
    }

    @Test
    fun despuesGanaLoQueCambioEnEsteTelefono() {
        val antes = Preferencias("Sam", Rincon(), Ajustes())
        val telefono = avance(nombre = "Sam", rincon = Rincon(ropa = setOf(Prenda.GORRO)))
        val nube = avance(nombre = "Sam", ajustes = Ajustes(foco = 50))
        val junto = juntar(telefono, nube, antes).preferencias
        assertEquals(setOf(Prenda.GORRO), junto.rincon.ropa)
        assertEquals(50, junto.ajustes.foco)
    }
}
