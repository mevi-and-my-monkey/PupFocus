package com.mevi.pupfocus.dominio.calendario

import kotlin.test.Test
import kotlin.test.assertEquals

class FechaTest {
    @Test
    fun conoceLosDiasBisiestosYElCambioDeAnio() {
        assertEquals(Fecha(1970, 1, 1), fechaDe(0))
        assertEquals(Fecha(1969, 12, 31), fechaDe(-1))
        assertEquals(Fecha(2024, 2, 29), fechaDe(19_782))
        assertEquals(Fecha(2024, 3, 1), fechaDe(19_783))
        assertEquals(Fecha(2026, 12, 31), fechaDe(20_818))
        assertEquals(Fecha(2027, 1, 1), fechaDe(20_819))
    }

    @Test
    fun laSemanaEmpiezaEnLunes() {
        assertEquals(3, diaDeLaSemana(0))
        assertEquals(20_815, lunesDe(20_815))
        assertEquals(20_815, lunesDe(20_821))
        assertEquals(20_822, lunesDe(20_822))
    }
}
