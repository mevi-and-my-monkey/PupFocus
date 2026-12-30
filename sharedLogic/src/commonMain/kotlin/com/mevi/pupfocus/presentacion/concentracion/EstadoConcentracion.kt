package com.mevi.pupfocus.presentacion.concentracion

import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS

/** Lo que dibuja la pantalla de Concentración. tiempoHablado es para los lectores de pantalla. */
data class EstadoConcentracion(
    val saludo: String,
    val racha: String,
    val tiempo: String,
    val tiempoHablado: String,
)

fun estadoConcentracion(nombre: String, diasDeRacha: Int, faltanMs: Long): EstadoConcentracion {
    val segundosTotales = (faltanMs.coerceAtLeast(0) + SEGUNDO_MS - 1) / SEGUNDO_MS
    val minutos = segundosTotales / SEGUNDOS_POR_MINUTO
    val segundos = segundosTotales % SEGUNDOS_POR_MINUTO
    return EstadoConcentracion(
        saludo = if (nombre.isBlank()) "A concentrarse" else "A concentrarse, ${nombre.trim()}",
        racha = contar(diasDeRacha.toLong(), "día"),
        tiempo = "${dosCifras(minutos)}:${dosCifras(segundos)}",
        tiempoHablado = "Faltan ${contar(minutos, "minuto")} y ${contar(segundos, "segundo")}",
    )
}

/** Datos de muestra del diseño. Se quita en la fase 2, cuando haya un ciclo de verdad. */
fun ejemploConcentracion(): EstadoConcentracion =
    estadoConcentracion(nombre = "Sam", diasDeRacha = 5, faltanMs = 17 * MINUTO_MS + 47 * SEGUNDO_MS)

private const val SEGUNDO_MS = 1_000L
private const val SEGUNDOS_POR_MINUTO = 60L

private fun dosCifras(numero: Long): String = numero.toString().padStart(2, '0')

private fun contar(cantidad: Long, singular: String): String =
    if (cantidad == 1L) "1 $singular" else "$cantidad ${singular}s"
