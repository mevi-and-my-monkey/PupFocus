package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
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
import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.faltaEn
import com.mevi.pupfocus.dominio.ciclo.finDeLasSesiones
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import com.mevi.pupfocus.dominio.premios.premioDe
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import com.mevi.pupfocus.presentacion.texto.SEGUNDO_MS
import com.mevi.pupfocus.presentacion.texto.contar
import com.mevi.pupfocus.presentacion.texto.nombre
import com.mevi.pupfocus.presentacion.texto.tiempoDe

/** El estado se calcula con la hora que le pasan; aquí no hay ningún contador. */
class PresentadorInicio(
    private val control: ControlDelCiclo,
    private val registro: RegistroDeSesiones,
    private val ajustes: RepositorioDeAjustes,
) {
    private var elegida = Actividad.ESTUDIAR
    private var pidiendoPermiso = false
    private var desmarcadas = emptySet<String>()

    /** La sesión que acaba de terminar con la app abierta. */
    private var celebrada: SesionHecha? = null

    fun estado(ahora: Long): EstadoInicio {
        val porConfirmar = registro.porConfirmar()
        val ciclo = control.enCurso(ahora)
        val tramo = ciclo?.tramoEn(ahora)
        return when {
            porConfirmar.isNotEmpty() -> estadoAlVolver(porConfirmar, desmarcadas)
            ciclo != null && tramo != null -> momento(ciclo, tramo, ahora)
            pidiendoPermiso -> EstadoPermisoDeAvisos
            else -> antesDeEmpezar(ajustes.leer(), ahora)
        }
    }

    /** Milisegundos hasta que el texto de la pantalla cambie. */
    fun esperaHastaElCambio(ahora: Long): Long {
        val ciclo = control.enCurso(ahora)
        val alSiguienteMinuto = MINUTO_MS - ahora.mod(MINUTO_MS)
        return when {
            ciclo == null -> alSiguienteMinuto
            ciclo.enPausa -> minOf(alSiguienteMinuto, (ciclo.pausaHasta ?: Long.MAX_VALUE) - ahora)
            else -> (ciclo.faltaEn(ahora) - 1).mod(SEGUNDO_MS) + 1
        }
    }

    /**
     * Se llama cada vez que la pantalla consulta el reloj: anota la sesión que acaba de terminar.
     * Dice si anotó algo, porque entonces también cambian el rincón y el progreso.
     */
    fun alPasarElTiempo(ahora: Long): Boolean {
        val nuevas = registro.ponerAlDia(ahora)
        // Si terminó hace más, la app estaba cerrada y no se celebra.
        nuevas.singleOrNull()?.takeIf { ahora - it.fin < RECIEN_MS }?.let { celebrada = it }
        return nuevas.isNotEmpty()
    }

    /** Los avisos se vuelven a poner, por si el teléfono los borró. */
    fun alAbrirLaApp(ahora: Long) = control.reprogramarAvisos(ahora)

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

    fun pausarOContinuar(ahora: Long) = control.pausarOContinuar(ahora)
    fun pausarUnRato(ahora: Long) = control.pausarUnRato(ahora)
    fun reiniciar(ahora: Long) = control.reiniciar(ahora)
    fun terminar(ahora: Long) = control.terminar(ahora)

    /** También es "Seguir concentrado" en Sesión completa y "Empezar otro ciclo" en el descanso largo. */
    fun saltarDescanso(ahora: Long) = control.saltarDescanso(ahora)

    /** El descanso ya empezó solo: esto únicamente deja de celebrar. */
    fun tomarDescanso() {
        celebrada = null
    }

    fun marcarODesmarcar(sesion: String) {
        desmarcadas = if (sesion in desmarcadas) desmarcadas - sesion else desmarcadas + sesion
    }

    fun contarMarcadas() {
        registro.confirmar(registro.porConfirmar().map { it.id }.toSet() - desmarcadas)
        desmarcadas = emptySet()
    }

    private fun momento(ciclo: Ciclo, tramo: Tramo, ahora: Long): EstadoInicio {
        val falta = ciclo.faltaEn(ahora)
        return when {
            // El nombre llega en la fase 6.
            tramo.fase == Fase.FOCO ->
                estadoConcentracion(nombre = "", registro.diasDeRacha(ahora), falta, ciclo.enPausa)
            celebrada?.fin == tramo.inicio -> EstadoSesionCompleta(
                premio = premioDe(registro.contadas())?.let { Premio(it.id, it.alGanarlo) },
            )
            tramo.fase == Fase.CORTO -> EstadoDescansoCorto(tiempoDe(falta))
            else -> EstadoDescansoLargo(tiempoDe(falta), ciclo.sesiones)
        }
    }

    private fun antesDeEmpezar(valores: Ajustes, ahora: Long) = EstadoAntesDeEmpezar(
        actividades = Actividad.entries.map { OpcionDeActividad(it, it.nombre(), it == elegida) },
        minutos = valores.foco,
        puedeRestar = valores.puedeRestarFoco(),
        puedeSumar = valores.puedeSumarFoco(),
        resumen = "${contar(valores.ciclo.toLong(), "sesión", "sesiones")} con descansos de ${valores.corto} min.",
        terminaEn = finDeLasSesiones(valores.planDesde(ahora)) ?: ahora,
    )

    private companion object {
        const val RECIEN_MS = 5_000L
    }
}
