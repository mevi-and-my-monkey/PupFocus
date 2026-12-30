package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.casosdeuso.BloqueoDePrueba
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MomentosTest {
    private val almacen = AlmacenEnMemoria().also { AjustesEnAlmacen(it).guardar(Ajustes(avisos = false)) }
    private val inicio = dependenciasDePrueba(almacen, ProgramadorDePrueba(), BloqueoDePrueba()).inicio

    /** Como la pantalla: primero anota lo que terminó y después pide el estado. */
    private fun ver(minuto: Int, segundo: Int = 0): EstadoInicio {
        val ahora = minuto * MINUTO_MS + segundo * 1_000
        inicio.alPasarElTiempo(ahora)
        return inicio.estado(ahora)
    }

    @Test
    fun conLaAppAbiertaSeCelebraConSuPremio() {
        inicio.empezar(0)
        assertEquals(Premio("tapete", "Tapete"), assertIs<EstadoSesionCompleta>(ver(25)).premio)
        inicio.tomarDescanso()
        assertEquals("04:00", assertIs<EstadoDescansoCorto>(ver(26)).tiempo.texto)
        assertNull(assertIs<EstadoSesionCompleta>(ver(55)).premio)
        assertIs<EstadoConcentracion>(ver(60))
        assertEquals("Lámpara cálida", assertIs<EstadoSesionCompleta>(ver(85)).premio?.nombre)
    }

    @Test
    fun alCelebrarDiceQueElDescansoYaEmpezo() {
        inicio.empezar(0)
        val primera = assertIs<EstadoSesionCompleta>(ver(25))
        assertEquals("Terminaste la sesión 1 de 4", primera.avance)
        assertEquals("Tu descanso ya empezó: 05:00", primera.descanso.texto)
        assertEquals("Tu descanso ya empezó: 04:50", assertIs<EstadoSesionCompleta>(ver(25, 10)).descanso.texto)
        inicio.tomarDescanso()
        assertEquals("Sigue la sesión 2 de 4", assertIs<EstadoDescansoCorto>(ver(26)).sigue)
    }

    @Test
    fun alCelebrarLaUltimaDiceQueTerminoTodas() {
        inicio.empezar(0)
        listOf(30, 60, 90).forEach { ver(it) }
        val ultima = assertIs<EstadoSesionCompleta>(ver(115))
        assertEquals("Terminaste las 4 sesiones", ultima.avance)
        assertEquals("Tu descanso largo ya empezó: 15:00", ultima.descanso.texto)
        assertEquals("Tu descanso largo ya empezó. Faltan 15 minutos y 0 segundos", ultima.descanso.hablado)
    }

    @Test
    fun alVolverDespuesDeUnaSolaVaDirectoAlDescanso() {
        inicio.empezar(0)
        assertIs<EstadoDescansoCorto>(ver(26))
        assertEquals("1 día", assertIs<EstadoConcentracion>(ver(31)).racha)
    }

    @Test
    fun seguirConcentradoEmpiezaLaSiguienteSesion() {
        inicio.empezar(0)
        ver(25)
        inicio.saltarDescanso(25 * MINUTO_MS + 9_000)
        assertEquals("25:00", assertIs<EstadoConcentracion>(ver(25, 9)).tiempo.texto)
    }

    @Test
    fun elDescansoLargoEsperaYPuedeEmpezarOtroCiclo() {
        inicio.empezar(0)
        listOf(30, 60, 90).forEach { ver(it) }
        assertEquals(4, assertIs<EstadoDescansoLargo>(ver(116)).sesiones)
        inicio.saltarDescanso(117 * MINUTO_MS)
        assertIs<EstadoConcentracion>(ver(117))
        assertIs<EstadoDescansoCorto>(ver(143))
        inicio.terminar(143 * MINUTO_MS)
        assertIs<EstadoAntesDeEmpezar>(ver(143))
    }

    @Test
    fun seguirConcentradoEnLaUltimaSesionEmpiezaOtroCiclo() {
        inicio.empezar(0)
        listOf(30, 60, 90).forEach { ver(it) }
        assertIs<EstadoSesionCompleta>(ver(115))
        inicio.saltarDescanso(115 * MINUTO_MS + 5_000)
        assertIs<EstadoConcentracion>(ver(116))
        assertIs<EstadoSesionCompleta>(ver(140, 5))
    }

    @Test
    fun alVolverUsaLosTextosDelDiseno() {
        inicio.empezar(0)
        val pregunta = assertIs<EstadoAlVolver>(ver(61))
        assertEquals("Pasaron dos sesiones. Marca las que sí hiciste.", pregunta.explicacion)
        assertEquals("Contar las dos", pregunta.boton)
        assertEquals(listOf("Estudiar", "Estudiar"), pregunta.sesiones.map { it.actividad })
        assertEquals(listOf("25 min", "25 min"), pregunta.sesiones.map { it.duracion })
        assertTrue(pregunta.sesiones.all { it.marcada })
    }

    @Test
    fun alVolverSoloCuentanLasMarcadasYSigueElMomentoActual() {
        inicio.empezar(0)
        val (primera, segunda) = assertIs<EstadoAlVolver>(ver(61)).sesiones
        inicio.marcarODesmarcar(primera.id)
        assertEquals("Contar una", assertIs<EstadoAlVolver>(ver(61)).boton)
        inicio.marcarODesmarcar(segunda.id)
        assertEquals("No contar ninguna", assertIs<EstadoAlVolver>(ver(61)).boton)
        inicio.marcarODesmarcar(segunda.id)
        inicio.contarMarcadas()
        assertIs<EstadoConcentracion>(ver(61))
        // La siguiente es la segunda que cuenta: todavía no toca la lámpara.
        assertNull(assertIs<EstadoSesionCompleta>(ver(85)).premio)
    }

    @Test
    fun laPausaDeCincoMinutosDespiertaLaPantallaATiempo() {
        inicio.empezar(0)
        inicio.pausarUnRato(10 * MINUTO_MS + 20_000)
        assertTrue(assertIs<EstadoConcentracion>(ver(15)).enPausa)
        // En pausa se vuelve a ver cada segundo, por si se continuó desde la pantalla de bloqueo.
        assertEquals(1_000, inicio.esperaHastaElCambio(15 * MINUTO_MS))
        assertEquals(500, inicio.esperaHastaElCambio(15 * MINUTO_MS + 19_500))
        assertEquals(false, assertIs<EstadoConcentracion>(ver(15, 20)).enPausa)
    }

    @Test
    fun unToqueTardioNoPausaElDescanso() {
        inicio.empezar(0)
        inicio.pausarOContinuar(25 * MINUTO_MS)
        assertEquals("04:00", assertIs<EstadoDescansoCorto>(ver(26)).tiempo.texto)
    }
}
