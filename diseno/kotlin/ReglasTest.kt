package com.mevi.pupfocus

import kotlin.test.Test

class ReglasTest {
    @Test
    fun reglas() {
        val p = planCiclo(0, 25, 5, 15, 4)
        check(p.size == 8 && p.last().fin == 130 * 60_000L && p.last().fase == Fase.LARGO)
        check(p.zipWithNext().all { (a, b) -> a.fin == b.inicio })
        check(tramoActual(p, 26 * 60_000L)!!.fase == Fase.CORTO && tramoActual(p, 130 * 60_000L) == null)
        val q = recorrer(p, 10 * 60_000L, 40 * 60_000L); check(q.size == 8 && q.first().fin == 55 * 60_000L)
        check(sesionesTerminadas(p, 0, 56 * 60_000L).size == 2)
        val a = avisosDe(p, 4); check(a.size == 11 && a.zipWithNext().all { (x, y) -> x.cuando <= y.cuando })
        check(avisosDe(planCiclo(0, 25, 5, 15, 8), 8).size == 23)
        check(OBJETOS.size == 24 && Lugar.entries.all { l -> OBJETOS.count { it.lugar == l } == 6 })
        check(!abierto(Lugar.RECAMARA, 10) && abierto(Lugar.RECAMARA, 11) && abierto(Lugar.COCINA, 29) && abierto(Lugar.PATIO, 53) && !abierto(Lugar.PATIO, 52))
        var r = Racha(0, -5); r = r.conSesion(10); r = r.conSesion(10); r = r.conSesion(11); check(r.dias == 2 && r.visible(12) == 2 && r.visible(13) == 0 && r.conSesion(13).dias == 1)
    }
}
