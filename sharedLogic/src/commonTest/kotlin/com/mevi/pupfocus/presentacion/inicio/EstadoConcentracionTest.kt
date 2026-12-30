package com.mevi.pupfocus.presentacion.inicio

import kotlin.test.Test
import kotlin.test.assertEquals

class EstadoConcentracionTest {
    private fun tiempo(faltanMs: Long) = estadoConcentracion("Sam", 5, faltanMs, SESION).tiempo.texto

    @Test
    fun usaLosTextosDelDiseno() {
        val estado = estadoConcentracion("Sam", 5, (17 * 60 + 47) * 1_000L, SESION)
        assertEquals("A concentrarse, Sam", estado.saludo)
        assertEquals("5 días", estado.racha)
        assertEquals("17:47", estado.tiempo.texto)
        assertEquals("Faltan 17 minutos y 47 segundos", estado.tiempo.hablado)
    }

    @Test
    fun soloLlegaACeroCuandoYaNoFaltaNada() {
        assertEquals("25:00", tiempo(25 * 60_000L))
        assertEquals("25:00", tiempo(25 * 60_000L - 1))
        assertEquals("00:01", tiempo(1))
        assertEquals("00:00", tiempo(0))
        assertEquals("00:00", tiempo(-1))
    }

    @Test
    fun sinNombreYConUnSoloDia() {
        val estado = estadoConcentracion(nombre = " ", diasDeRacha = 1, faltanMs = 61_000, sesion = SESION)
        assertEquals("A concentrarse", estado.saludo)
        assertEquals("1 día", estado.racha)
        assertEquals("Faltan 1 minuto y 1 segundo", estado.tiempo.hablado)
    }

    @Test
    fun terminarAntesDiceLosMinutosQueFaltan() {
        fun texto(faltanMs: Long) = estadoConcentracion("", 0, faltanMs, SESION).alTerminarAntes
        assertEquals("Te faltan 18 minutos. Ramón puede esperarte si necesitas una pausa.", texto(1_066_000))
        assertEquals("Te falta 1 minuto. Ramón puede esperarte si necesitas una pausa.", texto(20_000))
    }

    private companion object {
        const val SESION = "Sesión 1 de 4"
    }
}
