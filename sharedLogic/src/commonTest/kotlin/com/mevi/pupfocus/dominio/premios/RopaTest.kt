package com.mevi.pupfocus.dominio.premios

import com.mevi.pupfocus.dominio.premios.Prenda.CAPA
import com.mevi.pupfocus.dominio.premios.Prenda.CORBATA
import com.mevi.pupfocus.dominio.premios.Prenda.GORRO
import com.mevi.pupfocus.dominio.premios.Prenda.LENTES
import com.mevi.pupfocus.dominio.premios.Prenda.PALIACATE
import kotlin.test.Test
import kotlin.test.assertEquals

class RopaTest {
    @Test
    fun seGanaConLosDiasDeRachaDeLaGuia() {
        fun ganadas(racha: Int) = Prenda.entries.count { it.ganada(racha) }
        assertEquals(listOf(1, 1, 2, 3, 4, 5), listOf(0, 2, 3, 5, 10, 20).map(::ganadas))
    }

    @Test
    fun enElCuelloSoloCabeUnaYElRestoSeCombina() {
        val conTodo = setOf(PALIACATE).ponerOQuitar(GORRO).ponerOQuitar(LENTES).ponerOQuitar(CORBATA)
        assertEquals(setOf(GORRO, LENTES, CORBATA), conTodo)
        assertEquals(setOf(GORRO, LENTES, CAPA), conTodo.ponerOQuitar(CAPA))
        assertEquals(setOf(GORRO, LENTES), conTodo.ponerOQuitar(CORBATA))
    }

    @Test
    fun cadaRetratoRecuerdaUnLogro() {
        assertEquals(listOf(Retrato.PALIACATE), retratosGanados(0, false, 0))
        assertEquals(listOf(Retrato.RISA, Retrato.PALIACATE), retratosGanados(1, false, 1))
        assertEquals(Retrato.entries - Retrato.LENTES, retratosGanados(9, true, 6))
        assertEquals(Retrato.entries, retratosGanados(9, true, 10))
    }
}
