package com.mevi.pupfocus.presentacion.progreso

import com.mevi.pupfocus.dominio.ciclo.Actividad.ESTUDIAR
import com.mevi.pupfocus.dominio.ciclo.Actividad.LEER
import com.mevi.pupfocus.dominio.ciclo.Actividad.TRABAJAR
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import com.mevi.pupfocus.presentacion.CasaDePrueba
import com.mevi.pupfocus.presentacion.mediodia
import com.mevi.pupfocus.presentacion.sesion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** El día 20815 es lunes, 28 de diciembre de 2026. */
class PresentadoresDeProgresoTest {
    private val lunes = 20_815L
    private val jueves = lunes + 3
    private val viernes = lunes + 4
    private val sabado = lunes + 5

    private fun progreso(sesiones: List<SesionHecha>, racha: Racha = Racha(0, 0)) =
        CasaDePrueba(sesiones, racha).let { PresentadorProgreso(it.registro, it.calendario) }

    private fun historial(vararg sesiones: SesionHecha) =
        CasaDePrueba(sesiones.toList()).let { PresentadorHistorial(it.registro, it.calendario) }

    @Test
    fun sinSesionesContadasEsElPrimerDia() {
        assertEquals(ProgresoVacio, progreso(emptyList()).estado(mediodia(lunes)))
        assertEquals(ProgresoVacio, progreso(listOf(sesion(lunes, 0, cuenta = false))).estado(mediodia(lunes)))
    }

    @Test
    fun sumaSoloEstaSemanaYGuardaLosRetratos() {
        val sesiones = listOf(
            sesion(lunes - 1, 600),
            sesion(lunes, 600, minutos = 50),
            sesion(jueves, 600, minutos = 50),
            sesion(jueves, 700, minutos = 50, cierraCiclo = true),
        )
        val estado = assertIs<ProgresoConSesiones>(progreso(sesiones, Racha(6, jueves)).estado(mediodia(viernes)))
        assertEquals("6 días", estado.racha)
        assertEquals("2h 30m", estado.tiempo)
        assertEquals("LMXJVSD", estado.semana.joinToString("") { it.letra })
        assertEquals(listOf(0.5f, 0f, 0f, 1f, 0f, 0f, 0f), estado.semana.map { it.altura })
        assertEquals("Jueves, 1h 40m", estado.semana[3].hablado)
        assertEquals("5 / 6", estado.cuantos)
        assertEquals(listOf(RetratoPendiente("Racha de", "10 días")), estado.faltan)
        assertEquals(listOf("gorro", "corbata", "risa", "paliacate", "dormido"), estado.retratos.map { it.id })
    }

    @Test
    fun cadaHuecoDiceComoSeGanaSuRetrato() {
        val estado = assertIs<ProgresoConSesiones>(progreso(listOf(sesion(lunes, 600))).estado(mediodia(lunes)))
        assertEquals("2 / 6", estado.cuantos)
        assertEquals(
            listOf("Racha de 3 días", "Racha de 5 días", "Un ciclo completo", "Racha de 10 días"),
            estado.faltan.map { "${it.meta} ${it.cuanto}" },
        )
        assertEquals("Falta un retrato: racha de 3 días", estado.faltan.first().hablado)
    }

    @Test
    fun laSesionCuentaEnElDiaEnQueTermina() {
        val estado = progreso(listOf(sesion(lunes - 1, 1_430))).estado(mediodia(lunes))
        assertEquals("25 min", assertIs<ProgresoConSesiones>(estado).tiempo)
    }

    @Test
    fun elHistorialComoEnElDiseno() {
        val dias = historial(
            sesion(jueves, 510, TRABAJAR), sesion(jueves, 540, TRABAJAR), sesion(jueves, 570, TRABAJAR),
            sesion(jueves, 1_140, LEER), sesion(jueves, 1_170, LEER),
            sesion(viernes, 540), sesion(viernes, 570, cuenta = false), sesion(viernes, 600),
            sesion(sabado, 620, LEER),
        ).estado(mediodia(sabado)).dias
        assertEquals(listOf("Sábado", "Viernes", "Jueves"), dias.map { it.nombre })
        assertEquals(listOf("1 sesión", "2 sesiones", "5 sesiones"), dias.map { it.total })
        assertEquals(listOf("Trabajar 3 sesiones 1h 15m", "Leer 2 sesiones 50 min"), dias.last().bloques.map {
            "${it.nombre} ${it.sesiones} ${it.duracion}"
        })
    }

    @Test
    fun conUnaHoraDeSeparacionEsOtroBloque() {
        val dia = historial(sesion(lunes, 540), sesion(lunes, 624), sesion(lunes, 709)).estado(mediodia(lunes)).dias.single()
        assertEquals(listOf("2 sesiones", "1 sesión"), dia.bloques.map { it.sesiones })
    }

    @Test
    fun losDiasDeAntesLlevanFecha() {
        val dias = historial(sesion(lunes - 1, 600), sesion(lunes - 400, 600), sesion(lunes, 600))
        assertEquals(listOf("Lunes", "Domingo", "23 de noviembre de 2025"), dias.estado(mediodia(lunes)).dias.map { it.nombre })
        assertEquals("27 de diciembre", dias.estado(mediodia(jueves + 3)).dias[1].nombre.removeSuffix(" de 2026"))
    }

    @Test
    fun filtraPorActividad() {
        val historial = historial(sesion(lunes, 540, ESTUDIAR), sesion(lunes, 600, LEER))
        assertEquals(listOf("Todo", "Estudiar", "Trabajar", "Leer"), historial.estado(0).filtros.map { it.nombre })
        historial.filtrar(LEER)
        val estado = historial.estado(mediodia(lunes))
        assertEquals("Leer", estado.filtros.single { it.elegido }.nombre)
        assertEquals(listOf("Leer"), estado.dias.single().bloques.map { it.nombre })
        historial.filtrar(TRABAJAR)
        assertEquals(emptyList(), historial.estado(mediodia(lunes)).dias)
    }
}
