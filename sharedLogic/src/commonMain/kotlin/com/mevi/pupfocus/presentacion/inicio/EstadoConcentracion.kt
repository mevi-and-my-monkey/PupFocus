package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.presentacion.texto.contar

/** Lo que dibuja la pantalla de Concentración. tiempoHablado es para los lectores de pantalla. */
data class EstadoConcentracion(
    val saludo: String,
    val racha: String,
    val tiempo: String,
    val tiempoHablado: String,
    val enPausa: Boolean,
) : EstadoInicio

fun estadoConcentracion(
    nombre: String,
    diasDeRacha: Int,
    fase: Fase,
    faltanMs: Long,
    enPausa: Boolean = false,
): EstadoConcentracion {
    val segundosTotales = (faltanMs.coerceAtLeast(0) + SEGUNDO_MS - 1) / SEGUNDO_MS
    val minutos = segundosTotales / SEGUNDOS_POR_MINUTO
    val segundos = segundosTotales % SEGUNDOS_POR_MINUTO
    return EstadoConcentracion(
        saludo = saludo(fase, nombre.trim()),
        racha = contar(diasDeRacha.toLong(), "día"),
        tiempo = "${dosCifras(minutos)}:${dosCifras(segundos)}",
        tiempoHablado = "Faltan ${contar(minutos, "minuto")} y ${contar(segundos, "segundo")}",
        enPausa = enPausa,
    )
}

internal const val SEGUNDO_MS = 1_000L
private const val SEGUNDOS_POR_MINUTO = 60L

private fun saludo(fase: Fase, nombre: String): String = when (fase) {
    Fase.FOCO -> if (nombre.isEmpty()) "A concentrarse" else "A concentrarse, $nombre"
    Fase.CORTO -> "Descanso corto"
    Fase.LARGO -> "Descanso largo"
}

private fun dosCifras(numero: Long): String = numero.toString().padStart(2, '0')
