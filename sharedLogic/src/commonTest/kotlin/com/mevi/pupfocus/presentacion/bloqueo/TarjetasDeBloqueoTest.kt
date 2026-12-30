package com.mevi.pupfocus.presentacion.bloqueo

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.pausar
import com.mevi.pupfocus.dominio.ciclo.planCiclo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TarjetasDeBloqueoTest {
    private val ciclo = Ciclo(planCiclo(0, foco = 25, corto = 5, largo = 15, ciclo = 4), 4, Actividad.ESTUDIAR)

    private fun en(minuto: Int, ciclo: Ciclo = this.ciclo) = assertNotNull(tarjetasDe(ciclo, minuto * MINUTO_MS))
    private fun TarjetaDeBloqueo.textos() = botones.map { it.texto }

    @Test
    fun enSesion() {
        val tarjetas = en(5)
        val actual = tarjetas.actual
        assertEquals("Estudiar", actual.titulo)
        assertEquals("Sesión 1 de 4", actual.detalle)
        assertEquals(listOf("Pausar", "Terminar"), actual.textos())
        assertEquals(RelojDeBloqueo(0, 25 * MINUTO_MS, null, 0.2f), actual.reloj?.copy(avance = 0.2f))
        assertEquals(0.2f, actual.reloj?.avance ?: 0f, 0.001f)
        assertEquals(25 * MINUTO_MS, tarjetas.cambiaEn)
    }

    @Test
    fun laSiguienteEsElDescanso() {
        val siguiente = assertNotNull(en(5).siguiente)
        assertEquals("Descanso corto", siguiente.titulo)
        assertEquals("Después, sesión 2", siguiente.detalle)
        assertEquals(listOf("Saltar descanso", "Terminar"), siguiente.textos())
        assertTrue(siguiente.ramonDuerme)
        assertEquals(30 * MINUTO_MS, siguiente.reloj?.fin)
    }

    @Test
    fun enPausaElTiempoNoAvanza() {
        val pausado = ciclo.pausar(10 * MINUTO_MS)
        val tarjetas = en(50, pausado)
        assertEquals("Sesión 1 de 4, en pausa", tarjetas.actual.detalle)
        assertEquals("15:00", tarjetas.actual.reloj?.detenido?.texto)
        assertEquals(0.4f, tarjetas.actual.reloj?.avance ?: 0f, 0.001f)
        assertEquals(listOf("Continuar", "Terminar"), tarjetas.actual.textos())
        assertNull(tarjetas.siguiente)
        assertNull(tarjetas.cambiaEn)
    }

    @Test
    fun laPausaCortaSigueSola() {
        val tarjetas = en(11, ciclo.pausar(10 * MINUTO_MS, minutos = 5))
        assertEquals(15 * MINUTO_MS, tarjetas.cambiaEn)
        val siguiente = assertNotNull(tarjetas.siguiente)
        assertEquals("Sesión 1 de 4", siguiente.detalle)
        assertNull(siguiente.reloj?.detenido)
        assertEquals(30 * MINUTO_MS, siguiente.reloj?.fin)
    }

    @Test
    fun despuesDelDescansoLargoRamonDespierta() {
        val tarjetas = en(116)
        assertEquals("Descanso largo", tarjetas.actual.titulo)
        assertEquals("¡Completaste el ciclo!", tarjetas.actual.detalle)
        assertEquals(listOf("Empezar otro ciclo", "Terminar por hoy"), tarjetas.actual.textos())
        assertEquals("Ramón ya despertó", tarjetas.siguiente?.titulo)
        assertNull(tarjetas.siguiente?.reloj)
        assertNull(tarjetasDe(ciclo, 130 * MINUTO_MS))
    }

    @Test
    fun laHoraDeFin() {
        assertEquals("Hasta las 10:13", hastaLas("10:13"))
        assertEquals("Hasta la 1:05 p.m.", hastaLas("1:05 p.m."))
        assertEquals("Hasta la 01:05", hastaLas("01:05"))
    }
}
