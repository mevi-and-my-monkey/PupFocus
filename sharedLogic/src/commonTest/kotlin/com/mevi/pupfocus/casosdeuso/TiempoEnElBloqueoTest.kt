package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo.CONTINUAR
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo.OTRO_CICLO
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo.PAUSAR
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo.SALTAR_DESCANSO
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo.TERMINAR
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.faltaEn
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TiempoEnElBloqueoTest {
    private val almacen = AlmacenEnMemoria()
    private val bloqueo = BloqueoDePrueba()
    private val app = dependenciasDePrueba(almacen, ProgramadorDePrueba(), bloqueo)
    private val control = app.control

    private fun empezar(avisos: Boolean = true) {
        AjustesEnAlmacen(almacen).guardar(Ajustes(avisos = avisos))
        control.empezar(Actividad.ESTUDIAR, 0)
    }

    @Test
    fun apareceAlEmpezarYSeQuitaAlTerminar() {
        empezar()
        assertNotNull(bloqueo.ciclo)
        control.responder(TERMINAR, MINUTO_MS)
        assertNull(bloqueo.ciclo)
        assertNull(control.enCurso(MINUTO_MS))
    }

    @Test
    fun conLasNotificacionesApagadasNoSale() {
        empezar(avisos = false)
        assertNull(bloqueo.ciclo)
        app.ajustes.avisar(true, MINUTO_MS)
        assertNotNull(bloqueo.ciclo)
        app.ajustes.avisar(false, 2 * MINUTO_MS)
        assertNull(bloqueo.ciclo)
    }

    @Test
    fun pausarDosVecesNoContinua() {
        empezar()
        control.responder(PAUSAR, 5 * MINUTO_MS)
        control.responder(PAUSAR, 6 * MINUTO_MS)
        assertTrue(assertNotNull(bloqueo.ciclo).enPausa)
        control.responder(CONTINUAR, 10 * MINUTO_MS)
        control.responder(CONTINUAR, 11 * MINUTO_MS)
        assertFalse(assertNotNull(bloqueo.ciclo).enPausa)
        assertEquals(19 * MINUTO_MS, bloqueo.ciclo?.faltaEn(11 * MINUTO_MS))
    }

    @Test
    fun unBotonDeOtroMomentoSoloLaPoneAlDia() {
        empezar()
        control.responder(SALTAR_DESCANSO, MINUTO_MS)
        control.responder(OTRO_CICLO, MINUTO_MS)
        assertEquals(24 * MINUTO_MS, control.enCurso(MINUTO_MS)?.faltaEn(MINUTO_MS))
        control.responder(PAUSAR, 26 * MINUTO_MS)
        assertFalse(assertNotNull(control.enCurso(26 * MINUTO_MS)).enPausa)
        assertEquals(26 * MINUTO_MS, bloqueo.hora)
    }

    @Test
    fun saltarElDescansoEmpiezaLaSiguiente() {
        empezar()
        control.responder(SALTAR_DESCANSO, 26 * MINUTO_MS)
        assertEquals(2, control.enCurso(26 * MINUTO_MS)?.tramoEn(26 * MINUTO_MS)?.sesion)
    }

    @Test
    fun otroCicloEmpiezaDesdeLaPrimera() {
        empezar()
        val enElLargo = 116 * MINUTO_MS
        control.responder(OTRO_CICLO, enElLargo)
        assertEquals(1, control.enCurso(enElLargo)?.tramoEn(enElLargo)?.sesion)
    }

    @Test
    fun alAcabarElCicloSeQuita() {
        empezar()
        control.actualizarBloqueo(30 * MINUTO_MS)
        assertNotNull(bloqueo.ciclo)
        control.actualizarBloqueo(130 * MINUTO_MS)
        assertNull(bloqueo.ciclo)
    }

    @Test
    fun conLaAppAbiertaCambiaConElTramo() {
        empezar()
        app.inicio.alPasarElTiempo(MINUTO_MS)
        app.inicio.alPasarElTiempo(2 * MINUTO_MS)
        assertEquals(MINUTO_MS, bloqueo.hora)
        app.inicio.alPasarElTiempo(25 * MINUTO_MS)
        assertEquals(25 * MINUTO_MS, bloqueo.hora)
    }
}
