package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import com.mevi.pupfocus.dominio.ajustes.planDesde
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos
import com.mevi.pupfocus.dominio.avisos.avisosDe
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
import com.mevi.pupfocus.dominio.ciclo.volverAlDescanso

/** Lo que la persona puede hacer con el ciclo. Cada cambio se guarda y vuelve a programar los avisos. */
class ControlDelCiclo(
    private val ciclos: RepositorioDeCiclo,
    private val ajustes: RepositorioDeAjustes,
    private val programador: ProgramadorDeAvisos,
) {
    /** null si no hay ciclo o si ya terminó. */
    fun enCurso(ahora: Long): Ciclo? = ciclos.leer()?.takeIf { it.tramoEn(ahora) != null }

    fun empezar(actividad: Actividad, ahora: Long) {
        val valores = ajustes.leer()
        guardar(Ciclo(valores.planDesde(ahora), valores.ciclo, actividad), ahora)
    }

    fun pausarOContinuar(ahora: Long) =
        cambiar(ahora) { if (it.enPausa) it.continuar(ahora) else it.pausar(ahora) }

    /** Repite solo la sesión o el descanso actual, no todo el ciclo. */
    fun reiniciar(ahora: Long) = cambiar(ahora) { it.reiniciarTramo(ahora) }

    /** Salta el descanso corto. En una sesión o en el descanso largo, termina el ciclo. */
    fun saltar(ahora: Long) = cambiar(ahora) { ciclo ->
        if (ciclo.tramoEn(ahora)?.fase == Fase.CORTO) ciclo.saltarTramo(ahora) else null
    }

    /** avisoDe es la hora del aviso que se tocó: uno viejo ya no puede cambiar la sesión actual. */
    fun responder(accion: AccionDeAviso, avisoDe: Long, ahora: Long) = cambiar(ahora) { ciclo ->
        when (accion) {
            AccionDeAviso.CINCO_MINUTOS_MAS ->
                if (ciclo.tramoEn(ahora)?.inicio == avisoDe) ciclo.volverAlDescanso(ahora, MINUTOS_EXTRA) else ciclo
            AccionDeAviso.HOY_YA_NO -> null
        }
    }

    /** Los teléfonos borran los avisos al reiniciarse o al forzar el cierre: aquí se vuelven a poner. */
    fun reprogramarAvisos(ahora: Long) = programarAvisos(enCurso(ahora), ahora)

    private fun cambiar(ahora: Long, cambio: (Ciclo) -> Ciclo?) {
        enCurso(ahora)?.let { guardar(cambio(it), ahora) }
    }

    private fun guardar(ciclo: Ciclo?, ahora: Long) {
        ciclos.guardar(ciclo)
        programarAvisos(ciclo, ahora)
    }

    private fun programarAvisos(ciclo: Ciclo?, ahora: Long) {
        val avisa = ciclo != null && !ciclo.enPausa && ajustes.leer().avisos == true
        programador.programar(if (avisa) avisosDe(ciclo.plan, ciclo.sesiones, ahora) else emptyList())
    }

    private companion object {
        const val MINUTOS_EXTRA = 5
    }
}
