package com.mevi.pupfocus.dominio.premios

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ObjetosTest {
    @Test
    fun cadaLugarTieneSeisObjetos() {
        assertEquals(24, OBJETOS.size)
        assertTrue(Lugar.entries.all { lugar -> OBJETOS.count { it.lugar == lugar } == 6 })
    }

    @Test
    fun unLugarSeAbreAlCompletarElAnterior() {
        assertTrue(abierto(Lugar.SALA, 0))
        assertFalse(abierto(Lugar.RECAMARA, 10))
        assertTrue(abierto(Lugar.RECAMARA, 11))
        assertFalse(abierto(Lugar.COCINA, 28))
        assertTrue(abierto(Lugar.COCINA, 29))
        assertFalse(abierto(Lugar.PATIO, 52))
        assertTrue(abierto(Lugar.PATIO, 53))
    }

    @Test
    fun losPremiosSalenDelTotalDeSesiones() {
        assertEquals(listOf("tapete", "lampara"), ganados(4).map { it.id })
        assertEquals("lampara", premioDe(3)?.id)
        assertNull(premioDe(2))
        assertEquals("planta", siguiente(3)?.id)
        assertNull(siguiente(77))
    }
}
