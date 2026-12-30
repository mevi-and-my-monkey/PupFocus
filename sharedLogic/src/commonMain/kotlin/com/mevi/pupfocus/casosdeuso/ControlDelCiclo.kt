package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import com.mevi.pupfocus.dominio.ajustes.planAlEmpezar
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos
import com.mevi.pupfocus.dominio.avisos.Sonido
import com.mevi.pupfocus.dominio.avisos.avisosDe
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo
import com.mevi.pupfocus.dominio.bloqueo.PantallaDeBloqueo
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.RepositorioDeCiclo
import com.mevi.pupfocus.dominio.ciclo.alDia
import com.mevi.pupfocus.dominio.ciclo.continuar
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.pausar
import com.mevi.pupfocus.dominio.ciclo.reiniciarTramo
import com.mevi.pupfocus.dominio.ciclo.saltarTramo
import com.mevi.pupfocus.dominio.ciclo.sesionQueEspera
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import com.mevi.pupfocus.dominio.ciclo.volverAlDescanso

/**
 * Lo que la persona puede hacer con el ciclo. Cada cambio se guarda, vuelve a programar los avisos
 * y actualiza la pantalla de bloqueo.
 * Antes de cambiar el plan se anotan las sesiones que ya terminaron, para no perderlas.
 */
class ControlDelCiclo(
    private val ciclos: RepositorioDeCiclo,
    private val ajustes: RepositorioDeAjustes,
    private val registro: RegistroDeSesiones,
    private val programador: ProgramadorDeAvisos,
    private val bloqueo: PantallaDeBloqueo,
) {
    /** null si no hay ciclo o si ya terminó. */
    fun enCurso(ahora: Long): Ciclo? = ciclos.leer()?.alDia(ahora)?.takeIf { it.tramoEn(ahora) != null }

    fun empezar(actividad: Actividad, ahora: Long) {
        registro.ponerAlDia(ahora)
        guardar(cicloDesde(sesionPorEmpezar(ahora), actividad, ahora), ahora)
    }

    /** 1, salvo que un ciclo esté esperando su siguiente sesión. */
    fun sesionPorEmpezar(ahora: Long): Int =
        ciclos.leer()?.alDia(ahora)?.sesionQueEspera(ahora)?.takeIf { it <= ajustes.leer().ciclo } ?: 1

    /** La del último ciclo; null si se terminó antes. */
    fun ultimaActividad(): Actividad? = ciclos.leer()?.actividad

    fun pausarOContinuar(ahora: Long) = cambiarSesion(ahora) {
        if (it.enPausa) it.continuar(ahora) else it.pausar(ahora)
    }

    /** Una pausa corta que termina sola. */
    fun pausarUnRato(ahora: Long) = cambiarSesion(ahora) { it.pausar(ahora, MINUTOS_DE_PAUSA) }

    /** Repite solo la sesión actual, no todo el ciclo. */
    fun reiniciar(ahora: Long) = cambiarSesion(ahora) { it.reiniciarTramo(ahora) }

    /** Empieza la siguiente sesión en este momento; después del descanso largo, otro ciclo. */
    fun saltarDescanso(ahora: Long) = cambiar(ahora) { ciclo ->
        val descanso = ciclo.tramoEn(ahora)
        when {
            descanso == null || descanso.fase == Fase.FOCO -> ciclo
            descanso != ciclo.plan.last() -> ciclo.saltarTramo(ahora)
            // Aquí termina el plan: sigue otra sesión del mismo ciclo o uno nuevo.
            else -> {
                val sigue = if (descanso.fase == Fase.CORTO) descanso.sesion + 1 else 1
                cicloDesde(sigue.takeIf { it <= ajustes.leer().ciclo } ?: 1, ciclo.actividad, ahora)
            }
        }
    }

    /** Cancela el plan. Si había una sesión a medias, no cuenta. */
    fun terminar(ahora: Long) = cambiar(ahora) { null }

    /** avisoDe es la hora del aviso que se tocó: uno viejo ya no puede cambiar la sesión actual. */
    fun responder(accion: AccionDeAviso, avisoDe: Long, ahora: Long) = when (accion) {
        AccionDeAviso.CINCO_MINUTOS_MAS -> cambiar(ahora) {
            if (it.tramoEn(ahora)?.inicio == avisoDe) it.volverAlDescanso(ahora, MINUTOS_EXTRA) else it
        }
        AccionDeAviso.HOY_YA_NO -> terminar(ahora)
    }

    /** Los botones de la pantalla de bloqueo. Uno que ya no corresponde al momento solo la pone al día. */
    fun responder(accion: AccionDeBloqueo, ahora: Long) {
        when (accion) {
            AccionDeBloqueo.PAUSAR -> cambiarSesion(ahora) { if (it.enPausa) it else it.pausar(ahora) }
            AccionDeBloqueo.CONTINUAR -> cambiarSesion(ahora) { it.continuar(ahora) }
            AccionDeBloqueo.SALTAR_DESCANSO, AccionDeBloqueo.OTRO_CICLO -> saltarDescanso(ahora)
            AccionDeBloqueo.TERMINAR -> terminar(ahora)
        }
        actualizarBloqueo(ahora)
    }

    /** Se llama al cambiar de tramo con la app cerrada, si el teléfono lo permite. */
    fun actualizarBloqueo(ahora: Long) = mostrarEnBloqueo(enCurso(ahora), ahora)

    /** Anota las sesiones que ya terminaron. */
    fun ponerAlDia(ahora: Long) {
        registro.ponerAlDia(ahora)
    }

    /** Quita el ciclo, aunque ya haya terminado, junto con sus avisos. */
    fun olvidar(ahora: Long) = guardar(null, ahora)

    /** Los teléfonos borran los avisos al reiniciarse o al forzar el cierre: aquí se vuelven a poner. */
    fun reprogramarAvisos(ahora: Long) = programarAvisos(enCurso(ahora), ahora)

    private fun cicloDesde(sesion: Int, actividad: Actividad, ahora: Long): Ciclo {
        val valores = ajustes.leer()
        return Ciclo(valores.planAlEmpezar(ahora, sesion), valores.ciclo, actividad)
    }

    /** Un toque que llega cuando la sesión ya terminó no debe cambiar el descanso. */
    private fun cambiarSesion(ahora: Long, cambio: (Ciclo) -> Ciclo) = cambiar(ahora) {
        if (it.tramoEn(ahora)?.fase == Fase.FOCO) cambio(it) else it
    }

    private fun cambiar(ahora: Long, cambio: (Ciclo) -> Ciclo?) {
        registro.ponerAlDia(ahora)
        enCurso(ahora)?.let { guardar(cambio(it), ahora) }
    }

    private fun guardar(ciclo: Ciclo?, ahora: Long) {
        ciclos.guardar(ciclo)
        programarAvisos(ciclo, ahora)
    }

    private fun programarAvisos(ciclo: Ciclo?, ahora: Long) {
        val valores = ajustes.leer()
        val avisos = if (ciclo != null && valores.avisos == true) avisosDe(ciclo, ahora) else emptyList()
        programador.programar(if (valores.ladridos) avisos else avisos.map { it.copy(sonido = Sonido.NINGUNO) })
        mostrarEnBloqueo(ciclo, ahora)
    }

    /** "Notificaciones" también decide si el tiempo se ve fuera de la app. */
    private fun mostrarEnBloqueo(ciclo: Ciclo?, ahora: Long) =
        bloqueo.mostrar(ciclo.takeIf { ajustes.leer().avisos == true }, ahora)

    private companion object {
        const val MINUTOS_EXTRA = 5
        const val MINUTOS_DE_PAUSA = 5
    }
}
