package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import com.mevi.pupfocus.dominio.ajustes.planDesde
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.RepositorioDeCiclo
import com.mevi.pupfocus.dominio.ciclo.continuar
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.pausar
import com.mevi.pupfocus.dominio.ciclo.reiniciarTramo
import com.mevi.pupfocus.dominio.ciclo.saltarTramo
import com.mevi.pupfocus.dominio.ciclo.tramoEn

/** Lo que la persona puede hacer con el ciclo. Cada cambio queda guardado en el teléfono. */
class ControlDelCiclo(
    private val ciclos: RepositorioDeCiclo,
    private val ajustes: RepositorioDeAjustes,
) {
    /** null si no hay ciclo o si ya terminó. */
    fun enCurso(ahora: Long): Ciclo? = ciclos.leer()?.takeIf { it.tramoEn(ahora) != null }

    fun empezar(actividad: Actividad, ahora: Long) {
        val valores = ajustes.leer()
        ciclos.guardar(Ciclo(valores.planDesde(ahora), valores.ciclo, actividad))
    }

    fun pausarOContinuar(ahora: Long) =
        cambiar(ahora) { if (it.enPausa) it.continuar(ahora) else it.pausar(ahora) }

    /** Repite solo la sesión o el descanso actual, no todo el ciclo. */
    fun reiniciar(ahora: Long) = cambiar(ahora) { it.reiniciarTramo(ahora) }

    /** Salta el descanso corto. En una sesión o en el descanso largo, termina el ciclo. */
    fun saltar(ahora: Long) = cambiar(ahora) { ciclo ->
        if (ciclo.tramoEn(ahora)?.fase == Fase.CORTO) ciclo.saltarTramo(ahora) else null
    }

    private fun cambiar(ahora: Long, cambio: (Ciclo) -> Ciclo?) {
        enCurso(ahora)?.let { ciclos.guardar(cambio(it)) }
    }
}
