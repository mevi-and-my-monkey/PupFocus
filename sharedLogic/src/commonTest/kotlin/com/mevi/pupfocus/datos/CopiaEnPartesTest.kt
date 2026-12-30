package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.copia.Avance
import com.mevi.pupfocus.dominio.copia.Preferencias
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.rincon.Rincon
import com.mevi.pupfocus.presentacion.sesion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CopiaEnPartesTest {
    private val subidas = mutableListOf<Set<String>>()
    private val nube = NubeDeMuestra()
    private val copia = CopiaEnPartes(object : Nube by nube {
        override fun guardar(cuenta: String, textos: Map<String, String>, alTerminar: (Falla?) -> Unit) {
            subidas += textos.keys
            nube.guardar(cuenta, textos, alTerminar)
        }
    })
    private val avance = Avance(
        Preferencias("Sam", Rincon(setOf("tapete")), Ajustes(foco = 50)),
        // 5 de enero y 9 de febrero de 1970.
        listOf(sesion(4, 0), sesion(39, 0)),
        Racha(1, 39, mejor = 3),
    )

    private fun leer(): Pair<Avance?, Falla?> {
        var respuesta: Pair<Avance?, Falla?>? = null
        copia.leer("sam") { avance, falla -> respuesta = avance to falla }
        return respuesta!!
    }

    private fun guardar(avance: Avance): Falla? {
        var respuesta: Falla? = Falla.OTRA
        copia.guardar("sam", avance) { respuesta = it }
        return respuesta
    }

    @Test
    fun loGuardadoSeLeeIgual() {
        assertEquals(null to null, leer())
        assertNull(guardar(avance))
        assertEquals(setOf("general", "sesiones-1970-01", "sesiones-1970-02"), nube.textos["sam"]?.keys)
        assertEquals(avance to null, leer())
    }

    @Test
    fun soloSeSubeLoQueCambio() {
        guardar(avance)
        leer()
        guardar(avance)
        guardar(avance.copy(sesiones = avance.sesiones + sesion(40, 0)))
        assertEquals(listOf(setOf("general", "sesiones-1970-01", "sesiones-1970-02"), setOf("sesiones-1970-02")), subidas)
    }

    @Test
    fun siNoSeEntiendeNoSeToca() {
        guardar(avance)
        nube.textos["sam"] = nube.textos.getValue("sam") + ("sesiones-1970-01" to "[{\"id\":\"raro\"}]")
        assertEquals(null to Falla.OTRA, leer())
        nube.textos["sam"] = mapOf("sesiones-1970-01" to "[]")
        assertEquals(null to Falla.OTRA, leer())
    }

    @Test
    fun lasFallasSeAvisan() {
        nube.falla = Falla.SIN_INTERNET
        assertEquals(null to Falla.SIN_INTERNET, leer())
        assertEquals(Falla.SIN_INTERNET, guardar(avance))
        nube.falla = null
        guardar(avance)
        assertEquals(avance to null, leer())
    }
}
