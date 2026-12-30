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
import com.mevi.pupfocus.presentacion.texto.enQueSesionVa
import com.mevi.pupfocus.presentacion.texto.nombre
import com.mevi.pupfocus.presentacion.texto.tiempoDe

data class TarjetaDeBloqueo(
    val titulo: String,
    val detalle: String,
    val ramonDuerme: Boolean,
    val reloj: RelojDeBloqueo?,
    val botones: List<BotonDeBloqueo>,
)

data class BotonDeBloqueo(val accion: AccionDeBloqueo, val texto: String)

data class RelojDeBloqueo(val inicio: Long, val fin: Long, val detenido: Tiempo?, val avance: Float)

data class TarjetasDeBloqueo(val actual: TarjetaDeBloqueo, val siguiente: TarjetaDeBloqueo?, val cambiaEn: Long?)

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

fun hastaLas(hora: String): String =
    if (hora.substringBefore(':').toIntOrNull() == 1) "Hasta la $hora" else "Hasta las $hora"

private fun tarjeta(ciclo: Ciclo, tramo: Tramo, ahora: Long): TarjetaDeBloqueo {
    val falta = ciclo.faltaEn(ahora)
    return TarjetaDeBloqueo(
        titulo = when (tramo.fase) {
            Fase.FOCO -> ciclo.actividad.nombre()
            Fase.CORTO -> "Descanso corto"
            Fase.LARGO -> "Descanso largo"
        },
        detalle = when {
            tramo.fase == Fase.CORTO -> "Después, sesión ${tramo.sesion + 1}"
            tramo.fase == Fase.LARGO -> "¡Completaste el ciclo!"
            else -> enQueSesionVa(ciclo, tramo)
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

private val YA_DESPERTO = TarjetaDeBloqueo(
    titulo = "Ramón ya despertó",
    detalle = "¿Empezamos otra?",
    ramonDuerme = false,
    reloj = null,
    botones = emptyList(),
)
