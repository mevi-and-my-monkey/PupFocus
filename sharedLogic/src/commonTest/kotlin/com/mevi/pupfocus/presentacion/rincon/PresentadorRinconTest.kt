package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.dominio.premios.OBJETOS
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.presentacion.CasaDePrueba
import com.mevi.pupfocus.presentacion.muchas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PresentadorRinconTest {
    private fun rincon(sesiones: Int) = CasaDePrueba(muchas(sesiones)).let { PresentadorRincon(it.arreglo, it.registro) }
    private fun PresentadorRincon.objetos() = assertIs<LugarAbierto>(estado().panel).objetos
    private fun PresentadorRincon.cerrado() = assertIs<LugarCerrado>(estado().panel)

    @Test
    fun laSalaComoEnElDiseno() {
        val rincon = rincon(9)
        val sala = rincon.estado()
        assertEquals("Sala", sala.nombre)
        assertEquals("5 de 6 objetos", sala.detalle)
        assertTrue(sala.seViste && sala.haySiguiente && !sala.hayAnterior)
        assertEquals(listOf("Tapete", "Cuadro", "Planta", "Lámpara", "Cojín", "Librero"), rincon.objetos().map { it.nombre })
        assertEquals(Opcion("librero", "Librero", puesto = false, falta = "2 sesiones"), rincon.objetos().last())
        assertEquals(listOf("tapete", "cuadro", "planta", "lampara", "cojin"), sala.habitacion.detras)
    }

    @Test
    fun ponerYQuitarSoloLoGanado() {
        val rincon = rincon(1)
        rincon.ponerOQuitar("tapete")
        rincon.ponerOQuitar("librero")
        assertTrue(rincon.estado().habitacion.detras.isEmpty())
        assertEquals("1 de 6 objetos", rincon.estado().detalle)
        rincon.ponerOQuitar("tapete")
        assertEquals(listOf("tapete"), rincon.estado().habitacion.detras)
    }

    @Test
    fun laRecamaraCerradaComoEnElDiseno() {
        val rincon = rincon(9).also { it.irAlSiguiente() }
        val recamara = rincon.estado()
        assertTrue(recamara.habitacion.cerrada && recamara.hayAnterior && !recamara.seViste)
        assertEquals("Cerrada", recamara.detalle)
        assertEquals(listOf("luna", "canasta", "camagris", "pato", "gato"), recamara.habitacion.detras)
        assertTrue(recamara.habitacion.delante.isEmpty())
        assertEquals(
            LugarCerrado("Completa la sala para abrirla. Te falta 1 objeto: el librero, en 2 sesiones.", "Ver la sala"),
            rincon.cerrado(),
        )
        rincon.irAlAnterior()
        assertEquals("Sala", rincon.estado().nombre)
    }

    @Test
    fun elPatioCerradoDiceCualSigue() {
        val rincon = rincon(4).also { r -> repeat(5) { r.irAlSiguiente() } }
        assertEquals("Patio", rincon.estado().nombre)
        assertFalse(rincon.estado().haySiguiente)
        assertEquals("Cerrado", rincon.estado().detalle)
        assertEquals(
            "Completa la cocina para abrirlo. Te faltan 6 objetos. El siguiente es el plato, en 29 sesiones.",
            rincon.cerrado().explicacion,
        )
    }

    @Test
    fun laCobijaVaDelanteDeRamon() {
        val recamara = rincon(29).also { it.irAlSiguiente() }.estado()
        assertEquals(listOf("cobija"), recamara.habitacion.delante)
        assertEquals(listOf("luna", "canasta", "camagris", "pato", "gato"), recamara.habitacion.detras)
    }

    @Test
    fun todosLosObjetosTienenSuArticulo() {
        assertEquals(
            "el tapete, la lámpara, la planta, el cuadro, el cojín, el librero, la cama gris, la cobija, el pato, " +
                "el gato, la luna, la canasta, el plato, las croquetas, el reloj, la mesita, la repisa, el refri, " +
                "la pelota, el hueso, las macetas, las luces, la casita, la alberca",
            OBJETOS.joinToString { it.conArticulo() },
        )
    }

    @Test
    fun laRopaComoEnElDiseno() {
        val ropa = PresentadorRopa(CasaDePrueba(racha = Racha(dias = 1, ultimoDia = 1, mejor = 6)).arreglo)
        assertEquals("3 de 5", ropa.estado().detalle)
        assertEquals(listOf("Paliacate", "Gorro", "Corbata", "Lentes", "Capa"), ropa.estado().prendas.map { it.nombre })
        assertEquals(listOf(null, null, null, "racha de 10", "racha de 20"), ropa.estado().prendas.map { it.falta })
        assertEquals(Atuendo("paliacate", lentes = false, gorro = false), ropa.estado().atuendo)
        listOf("gorro", "corbata", "capa").forEach(ropa::ponerOQuitar)
        assertEquals(Atuendo("corbata", lentes = false, gorro = true), ropa.estado().atuendo)
        ropa.ponerOQuitar("corbata")
        assertEquals(Atuendo(null, lentes = false, gorro = true), ropa.estado().atuendo)
    }
}
