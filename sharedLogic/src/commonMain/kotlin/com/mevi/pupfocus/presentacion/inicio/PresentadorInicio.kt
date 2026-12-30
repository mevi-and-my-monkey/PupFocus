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

class PresentadorInicio(
    private val control: ControlDelCiclo,
    private val registro: RegistroDeSesiones,
    private val ajustes: CambioDeAjustes,
    private val encuentro: PrimerEncuentro,
    private val escenas: EleccionDeEscena,
) {
    private var elegida: Actividad? = null
    private var pidiendoPermiso = false
    private var desmarcadas = emptySet<String>()

    private var celebrada: SesionHecha? = null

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

    fun esperaHastaElCambio(ahora: Long): Long {
        val ciclo = control.enCurso(ahora)
        val alSiguienteMinuto = MINUTO_MS - ahora.mod(MINUTO_MS)
        return when {
            ciclo == null -> alSiguienteMinuto
            ciclo.enPausa -> ciclo.pausaHasta?.let { alSiguienteSegundo(it - ahora) } ?: SEGUNDO_MS
            else -> alSiguienteSegundo(ciclo.faltaEn(ahora))
        }
    }

    private fun alSiguienteSegundo(faltanMs: Long): Long = (faltanMs - 1).mod(SEGUNDO_MS) + 1

    fun alPasarElTiempo(ahora: Long): Boolean {
        val tramo = control.enCurso(ahora)?.tramoEn(ahora)
        if (tramo != tramoEnBloqueo) control.actualizarBloqueo(ahora)
        tramoEnBloqueo = tramo
        val nuevas = registro.ponerAlDia(ahora)
        nuevas.singleOrNull()?.takeIf { ahora - it.fin < RECIEN_MS }?.let { celebrada = it }
        return nuevas.isNotEmpty()
    }

    fun alAbrirLaApp(ahora: Long) = control.reprogramarAvisos(ahora)

    fun elegir(actividad: Actividad) {
        elegida = actividad
    }

    fun sumarMinutos() = ajustes.sumar(Medida.FOCO)
    fun restarMinutos() = ajustes.restar(Medida.FOCO)

    fun empezar(ahora: Long) {
        if (ajustes.leer().avisos == null) pidiendoPermiso = true else control.empezar(actividad(), ahora)
    }

    fun responderPermiso(quiereAvisos: Boolean, ahora: Long) {
        ajustes.avisar(quiereAvisos, ahora)
        pidiendoPermiso = false
        control.empezar(actividad(), ahora)
    }

    fun pausarOContinuar(ahora: Long) = control.pausarOContinuar(ahora)
    fun pausarUnRato(ahora: Long) = control.pausarUnRato(ahora)
    fun reiniciar(ahora: Long) = control.reiniciar(ahora)
    fun terminar(ahora: Long) = control.terminar(ahora)

    fun saltarDescanso(ahora: Long) = control.saltarDescanso(ahora)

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
