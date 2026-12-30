package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.casosdeuso.CambioDeAjustes
import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.casosdeuso.EleccionDeEscena
import com.mevi.pupfocus.casosdeuso.PrimerEncuentro
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.Medida
import com.mevi.pupfocus.dominio.ajustes.planDesde
import com.mevi.pupfocus.dominio.ajustes.puedeRestar
import com.mevi.pupfocus.dominio.ajustes.puedeSumar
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
import com.mevi.pupfocus.presentacion.texto.descansoQueCorre
import com.mevi.pupfocus.presentacion.texto.enQueSesionVa
import com.mevi.pupfocus.presentacion.texto.loQueSigue
import com.mevi.pupfocus.presentacion.texto.loQueTermino
import com.mevi.pupfocus.presentacion.texto.nombre
import com.mevi.pupfocus.presentacion.texto.sigueSolaEn
import com.mevi.pupfocus.presentacion.texto.tiempoDe

/** El estado se calcula con la hora que le pasan; aquí no hay ningún contador. */
class PresentadorInicio(
    private val control: ControlDelCiclo,
    private val registro: RegistroDeSesiones,
    private val ajustes: CambioDeAjustes,
    private val encuentro: PrimerEncuentro,
    private val escenas: EleccionDeEscena,
) {
    /** null mientras no elija: entonces es la del último ciclo. */
    private var elegida: Actividad? = null
    private var pidiendoPermiso = false
    private var desmarcadas = emptySet<String>()

    /** La sesión que acaba de terminar con la app abierta. */
    private var celebrada: SesionHecha? = null

    /** El tramo que ya se mostró en la pantalla de bloqueo. */
    private var tramoEnBloqueo: Tramo? = null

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
            // Se puede continuar desde la pantalla de bloqueo: por eso se vuelve a ver pronto.
            ciclo.enPausa -> ciclo.pausaHasta?.let { alSiguienteSegundo(it - ahora) } ?: SEGUNDO_MS
            else -> alSiguienteSegundo(ciclo.faltaEn(ahora))
        }
    }

    private fun alSiguienteSegundo(faltanMs: Long): Long = (faltanMs - 1).mod(SEGUNDO_MS) + 1

    /**
     * Se llama cada vez que la pantalla consulta el reloj: anota la sesión que acaba de terminar.
     * Dice si anotó algo, porque entonces también cambian el rincón y el progreso.
     * Si empezó otro tramo, también cambia la pantalla de bloqueo.
     */
    fun alPasarElTiempo(ahora: Long): Boolean {
        val tramo = control.enCurso(ahora)?.tramoEn(ahora)
        if (tramo != tramoEnBloqueo) control.actualizarBloqueo(ahora)
        tramoEnBloqueo = tramo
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

    fun sumarMinutos() = ajustes.sumar(Medida.FOCO)
    fun restarMinutos() = ajustes.restar(Medida.FOCO)

    /** La primera vez pregunta por los avisos antes de empezar. */
    fun empezar(ahora: Long) {
        if (ajustes.leer().avisos == null) pidiendoPermiso = true else control.empezar(actividad(), ahora)
    }

    /** Con avisos o sin ellos, la sesión empieza. */
    fun responderPermiso(quiereAvisos: Boolean, ahora: Long) {
        ajustes.avisar(quiereAvisos, ahora)
        pidiendoPermiso = false
        control.empezar(actividad(), ahora)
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
            tramo.fase == Fase.FOCO -> estadoConcentracion(
                nombre = encuentro.nombre(),
                diasDeRacha = registro.diasDeRacha(ahora),
                faltanMs = falta,
                sesion = enQueSesionVa(ciclo, tramo),
                enPausa = ciclo.enPausa,
                sigueEn = ciclo.pausaHasta?.let { sigueSolaEn(it - ahora) },
                escena = escenas.de(ciclo, tramo.sesion),
            )
            celebrada?.fin == tramo.inicio -> EstadoSesionCompleta(
                avance = loQueTermino(ciclo, tramo),
                descanso = descansoQueCorre(tramo.fase, falta),
                premio = premioDe(registro.contadas())?.let { Premio(it.id, it.alGanarlo) },
            )
            tramo.fase == Fase.CORTO -> EstadoDescansoCorto(tiempoDe(falta), loQueSigue(ciclo, tramo))
            else -> EstadoDescansoLargo(tiempoDe(falta), ciclo.sesiones)
        }
    }

    /** Con "Empezar automáticamente" apagado, aquí también se espera la siguiente sesión del ciclo. */
    private fun antesDeEmpezar(valores: Ajustes, ahora: Long): EstadoAntesDeEmpezar {
        val sesion = control.sesionPorEmpezar(ahora)
        val actividad = actividad()
        return EstadoAntesDeEmpezar(
            actividades = Actividad.entries.map { OpcionDeActividad(it, it.nombre(), it == actividad) },
            minutos = valores.foco,
            puedeRestar = valores.puedeRestar(Medida.FOCO),
            puedeSumar = valores.puedeSumar(Medida.FOCO),
            resumen = resumen(valores, faltan = valores.ciclo - sesion + 1),
            terminaEn = finDeLasSesiones(valores.planDesde(ahora, sesion)) ?: ahora,
        )
    }

    private fun resumen(valores: Ajustes, faltan: Int): String =
        if (faltan == 1) {
            "1 sesión y un descanso de ${valores.largo} min."
        } else {
            "$faltan sesiones con descansos de ${valores.corto} min."
        }

    private fun actividad(): Actividad = elegida ?: control.ultimaActividad() ?: Actividad.ESTUDIAR

    private companion object {
        const val RECIEN_MS = 5_000L
    }
}
