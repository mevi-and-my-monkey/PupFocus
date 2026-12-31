package com.mevi.pupfocus.datos

import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarioDelTelefonoTest {
    private val calendario = CalendarioDelTelefono()

    @Test
    fun elDiaCambiaALaMedianocheDelTelefono() {
        val dia = 20_000L
        val mediodia = dia * 86_400_000 + 43_200_000
        val medianoche = dia * 86_400_000 - desfaseLocal(mediodia)
        assertEquals(dia, calendario.diaDe(medianoche))
        assertEquals(dia - 1, calendario.diaDe(medianoche - 1))
    }
}
