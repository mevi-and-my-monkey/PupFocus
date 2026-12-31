package com.mevi.pupfocus.dominio.cuenta

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DatosTest {
    @Test
    fun seReconoceUnCorreo() {
        listOf("sam@correo.com", " sam@correo.com ", "a.b+c@mi.correo.mx").forEach { assertTrue(esCorreo(it), it) }
        listOf("", "sam", "sam@", "sam@correo", "@correo.com", "sam@@correo.com", "sam @correo.com", "sam@correo..com")
            .forEach { assertFalse(esCorreo(it), it) }
    }

    @Test
    fun paraCrearLaCuentaSeRevisaTodoEnOrden() {
        assertEquals(DatoPorCorregir.CORREO, revisarAlta("sam", "corta", "otra"))
        assertEquals(DatoPorCorregir.CONTRASENA_CORTA, revisarAlta("sam@correo.com", "1234567", "otra"))
        assertEquals(DatoPorCorregir.CONTRASENAS_DISTINTAS, revisarAlta("sam@correo.com", "ramon-duerme", "ramon-duerne"))
        assertNull(revisarAlta("sam@correo.com", "12345678", "12345678"))
    }

    @Test
    fun alEntrarSoloSePideQueHayaContrasena() {
        assertEquals(DatoPorCorregir.CONTRASENA_VACIA, revisarEntrada("sam@correo.com", ""))
        assertNull(revisarEntrada("sam@correo.com", "corta"))
    }

    @Test
    fun appleTodaviaNoSeOfrece() = assertEquals(listOf(Acceso.GOOGLE), ACCESOS)
}
