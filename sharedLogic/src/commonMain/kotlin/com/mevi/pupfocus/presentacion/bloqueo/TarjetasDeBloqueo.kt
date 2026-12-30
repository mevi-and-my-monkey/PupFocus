package com.mevi.pupfocus.presentacion.bloqueo

import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.alDia
import com.mevi.pupfocus.dominio.ciclo.enPausa
import com.mevi.pupfocus.dominio.ciclo.faltaEn
import com.mevi.pupfocus.dominio.ciclo.tramoEn
import com.mevi.pupfocus.presentacion.texto.Tiempo
import com.mevi.pupfocus.presentacion.texto.nombre
import com.mevi.pupfocus.presentacion.texto.tiempoDe

/** Lo que se ve con el teléfono bloqueado. */
data class TarjetaDeBloqueo(
    val titulo: String,
    val detalle: String,
    val ramonDuerme: Boolean,
    /** null cuando ya no hay nada que contar. */
    val reloj: RelojDeBloqueo?,
    val botones: List<BotonDeBloqueo>,
)

data class BotonDeBloqueo(val accion: AccionDeBloqueo, val texto: String)

/** El teléfono cuenta solo hasta fin. En pausa, detenido trae lo que falta y el tiempo no avanza. */
data class RelojDeBloqueo(val inicio: Long, val fin: Long, val detenido: Tiempo?, val avance: Float)

/**
 * La tarjeta de ahora y la que sigue desde cambiaEn, por si el teléfono puede cambiarla sin abrir la app.
 * En una pausa sin hora de regreso no sigue ninguna.
 */
data class TarjetasDeBloqueo(val actual: TarjetaDeBloqueo, val siguiente: TarjetaDeBloqueo?, val cambiaEn: Long?)

/** null si el ciclo ya terminó. */
fun tarjetasDe(ciclo: Ciclo, ahora: Long): TarjetasDeBloqueo? {
    val hoy = ciclo.alDia(ahora)
    val tramo = hoy.tramoEn(ahora) ?: return null
    val cambiaEn = if (hoy.enPausa) hoy.pausaHasta else tramo.fin
    return TarjetasDeBloqueo(
        actual = tarjeta(hoy, tramo, ahora),
        siguiente = cambiaEn?.let { hora ->
            val despues = hoy.alDia(hora)
            despues.tramoEn(hora)?.let { tarjeta(despues, it, hora) } ?: YA_DESPERTO
        },
        cambiaEn = cambiaEn,
    )
}

/** "Hasta las 10:13". La hora ya viene escrita como la usa el teléfono. */
fun hastaLas(hora: String): String =
    if (hora.substringBefore(':').toIntOrNull() == 1) "Hasta la $hora" else "Hasta las $hora"

private fun tarjeta(ciclo: Ciclo, tramo: Tramo, ahora: Long): TarjetaDeBloqueo {
    val falta = ciclo.faltaEn(ahora)
    val sesion = "Sesión ${tramo.sesion} de ${ciclo.sesiones}"
    return TarjetaDeBloqueo(
        titulo = when (tramo.fase) {
            Fase.FOCO -> ciclo.actividad.nombre()
            Fase.CORTO -> "Descanso corto"
            Fase.LARGO -> "Descanso largo"
        },
        detalle = when {
            tramo.fase == Fase.CORTO -> "Después, sesión ${tramo.sesion + 1}"
            tramo.fase == Fase.LARGO -> "¡Completaste el ciclo!"
            ciclo.enPausa -> "$sesion, en pausa"
            else -> sesion
        },
        ramonDuerme = tramo.fase != Fase.FOCO,
        reloj = RelojDeBloqueo(
            inicio = ahora + falta - (tramo.fin - tramo.inicio),
            fin = ahora + falta,
            detenido = if (ciclo.enPausa) tiempoDe(falta) else null,
            avance = 1f - falta.toFloat() / (tramo.fin - tramo.inicio),
        ),
        botones = botonesDe(tramo.fase, ciclo.enPausa),
    )
}

private fun botonesDe(fase: Fase, enPausa: Boolean): List<BotonDeBloqueo> = when (fase) {
    Fase.FOCO -> listOf(
        if (enPausa) {
            BotonDeBloqueo(AccionDeBloqueo.CONTINUAR, "Continuar")
        } else {
            BotonDeBloqueo(AccionDeBloqueo.PAUSAR, "Pausar")
        },
        BotonDeBloqueo(AccionDeBloqueo.TERMINAR, "Terminar"),
    )
    Fase.CORTO -> listOf(
        BotonDeBloqueo(AccionDeBloqueo.SALTAR_DESCANSO, "Saltar descanso"),
        BotonDeBloqueo(AccionDeBloqueo.TERMINAR, "Terminar"),
    )
    Fase.LARGO -> listOf(
        BotonDeBloqueo(AccionDeBloqueo.OTRO_CICLO, "Empezar otro ciclo"),
        BotonDeBloqueo(AccionDeBloqueo.TERMINAR, "Terminar por hoy"),
    )
}

/** Dice lo mismo que el último aviso. */
private val YA_DESPERTO = TarjetaDeBloqueo(
    titulo = "Ramón ya despertó",
    detalle = "¿Empezamos otra?",
    ramonDuerme = false,
    reloj = null,
    botones = emptyList(),
)
