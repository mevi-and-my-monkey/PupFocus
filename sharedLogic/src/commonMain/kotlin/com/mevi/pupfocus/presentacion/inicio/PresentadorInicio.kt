package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import com.mevi.pupfocus.dominio.ajustes.planDesde
import com.mevi.pupfocus.dominio.ajustes.puedeRestarFoco
import com.mevi.pupfocus.dominio.ajustes.puedeSumarFoco
import com.mevi.pupfocus.dominio.ajustes.restarFoco
import com.mevi.pupfocus.dominio.ajustes.sumarFoco
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.faltaEn
import com.mevi.pupfocus.dominio.ciclo.finDeLasSesiones
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import com.mevi.pupfocus.presentacion.texto.contar

/** El estado se calcula con la hora que le pasan; aquí no hay ningún contador. */
class PresentadorInicio(
    private val control: ControlDelCiclo,
    private val ajustes: RepositorioDeAjustes,
) {
    private var elegida = Actividad.ESTUDIAR
    private var pidiendoPermiso = false

    fun estado(ahora: Long): EstadoInicio =
        control.enCurso(ahora)?.let { enCurso(it, ahora) }
            ?: if (pidiendoPermiso) EstadoPermisoDeAvisos else antesDeEmpezar(ajustes.leer(), ahora)

    /** Milisegundos hasta que el texto de la pantalla cambie. */
    fun esperaHastaElCambio(ahora: Long): Long {
        val ciclo = control.enCurso(ahora)
        return when {
            ciclo == null || ciclo.enPausa -> MINUTO_MS - ahora.mod(MINUTO_MS)
            else -> (ciclo.faltaEn(ahora) - 1).mod(SEGUNDO_MS) + 1
        }
    }

    fun elegir(actividad: Actividad) {
        elegida = actividad
    }

    fun sumarMinutos() = ajustes.guardar(ajustes.leer().sumarFoco())
    fun restarMinutos() = ajustes.guardar(ajustes.leer().restarFoco())

    /** La primera vez pregunta por los avisos antes de empezar. */
    fun empezar(ahora: Long) {
        if (ajustes.leer().avisos == null) pidiendoPermiso = true else control.empezar(elegida, ahora)
    }

    /** Con avisos o sin ellos, la sesión empieza. */
    fun responderPermiso(quiereAvisos: Boolean, ahora: Long) {
        ajustes.guardar(ajustes.leer().copy(avisos = quiereAvisos))
        pidiendoPermiso = false
        control.empezar(elegida, ahora)
    }

    fun alAbrirLaApp(ahora: Long) = control.reprogramarAvisos(ahora)
    fun pausarOContinuar(ahora: Long) = control.pausarOContinuar(ahora)
    fun reiniciar(ahora: Long) = control.reiniciar(ahora)
    fun saltar(ahora: Long) = control.saltar(ahora)

    // El nombre llega en la fase 6 y la racha en la 4, cuando se guarden las sesiones hechas.
    private fun enCurso(ciclo: Ciclo, ahora: Long): EstadoConcentracion = estadoConcentracion(
        nombre = "",
        diasDeRacha = 0,
        fase = ciclo.tramoEn(ahora)?.fase ?: Fase.FOCO,
        faltanMs = ciclo.faltaEn(ahora),
        enPausa = ciclo.enPausa,
    )

    private fun antesDeEmpezar(valores: Ajustes, ahora: Long) = EstadoAntesDeEmpezar(
        actividades = Actividad.entries.map { OpcionDeActividad(it, it.nombre(), it == elegida) },
        minutos = valores.foco,
        puedeRestar = valores.puedeRestarFoco(),
        puedeSumar = valores.puedeSumarFoco(),
        resumen = "${contar(valores.ciclo.toLong(), "sesión", "sesiones")} con descansos de ${valores.corto} min.",
        terminaEn = finDeLasSesiones(valores.planDesde(ahora)) ?: ahora,
    )
}

private fun Actividad.nombre(): String = when (this) {
    Actividad.ESTUDIAR -> "Estudiar"
    Actividad.TRABAJAR -> "Trabajar"
    Actividad.LEER -> "Leer"
}
