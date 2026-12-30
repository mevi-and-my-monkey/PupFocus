package com.mevi.pupfocus.presentacion.texto

/** Lo que falta, para el reloj de la pantalla. hablado es para los lectores de pantalla. */
data class Tiempo(val texto: String, val hablado: String)

/** Redondea hacia arriba: solo llega a 00:00 cuando ya no falta nada. */
fun tiempoDe(faltanMs: Long): Tiempo {
    val segundosTotales = faltanMs.entreHaciaArriba(SEGUNDO_MS)
    val minutos = segundosTotales / SEGUNDOS_POR_MINUTO
    val segundos = segundosTotales % SEGUNDOS_POR_MINUTO
    return Tiempo(
        texto = "${dosCifras(minutos)}:${dosCifras(segundos)}",
        hablado = "Faltan ${contar(minutos, "minuto")} y ${contar(segundos, "segundo")}",
    )
}

internal const val SEGUNDO_MS = 1_000L
private const val SEGUNDOS_POR_MINUTO = 60L

internal fun Long.entreHaciaArriba(parte: Long): Long = (coerceAtLeast(0) + parte - 1) / parte

private fun dosCifras(numero: Long): String = numero.toString().padStart(2, '0')
