package com.mevi.pupfocus.presentacion.concentracion

import kotlin.test.Test
import kotlin.test.assertEquals

class EstadoConcentracionTest {
    private fun tiempo(faltanMs: Long) = estadoConcentracion("Sam", 5, faltanMs).tiempo

    @Test
    fun usaLosTextosDelDiseno() {
        val estado = ejemploConcentracion()
        assertEquals("A concentrarse, Sam", estado.saludo)
        assertEquals("5 días", estado.racha)
        assertEquals("17:47", estado.tiempo)
        assertEquals("Faltan 17 minutos y 47 segundos", estado.tiempoHablado)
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
        val estado = estadoConcentracion(nombre = " ", diasDeRacha = 1, faltanMs = 61_000)
        assertEquals("A concentrarse", estado.saludo)
        assertEquals("1 día", estado.racha)
        assertEquals("Faltan 1 minuto y 1 segundo", estado.tiempoHablado)
    }
}
