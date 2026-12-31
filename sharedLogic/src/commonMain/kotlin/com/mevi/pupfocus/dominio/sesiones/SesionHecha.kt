package com.mevi.pupfocus.dominio.sesiones

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.Tramo

data class SesionHecha(
    val id: String,
    val actividad: Actividad,
    val inicio: Long,
    val fin: Long,
    val minutos: Int,
    val cuenta: Boolean?,
    val cierraCiclo: Boolean = false,
)

fun sesionesHechas(
    terminadas: List<Tramo>,
    actividad: Actividad,
    sesionesDelCiclo: Int,
): List<SesionHecha> = terminadas.map {
    SesionHecha(
        id = it.inicio.toString(),
        actividad = actividad,
        inicio = it.inicio,
        fin = it.fin,
        minutos = ((it.fin - it.inicio) / MINUTO_MS).toInt(),
        cuenta = if (terminadas.size == 1) true else null,
        cierraCiclo = it.sesion == sesionesDelCiclo,
    )
}

interface RepositorioDeSesiones {
    fun leer(): List<SesionHecha>
    fun guardar(sesiones: List<SesionHecha>)
}
