package com.mevi.pupfocus.dominio.premios

import kotlin.test.Test
import kotlin.test.assertEquals

class RachaTest {
    private val racha = Racha(dias = 2, ultimoDia = 11)

    @Test
    fun subeUnaVezPorDia() {
        assertEquals(1, Racha(0, -5).conSesion(10).dias)
        assertEquals(racha, racha.conSesion(11))
        assertEquals(Racha(3, 12), racha.conSesion(12))
    }

    @Test
    fun unDiaSinSesionesLaRegresaACero() {
        assertEquals(2, racha.visible(12))
        assertEquals(0, racha.visible(13))
        assertEquals(1, racha.conSesion(13).dias)
    }

    @Test
    fun siLaFechaRetrocedeUnDiaSeQuedaIgual() {
        assertEquals(racha, racha.conSesion(10))
        assertEquals(2, racha.visible(10))
    }

    @Test
    fun laMejorNoSePierdeAlRomperse() {
        val rota = Racha(6, 11).conSesion(20)
        assertEquals(Racha(dias = 1, ultimoDia = 20, mejor = 6), rota)
        assertEquals(6, rota.conSesion(21).mejor)
    }
}
