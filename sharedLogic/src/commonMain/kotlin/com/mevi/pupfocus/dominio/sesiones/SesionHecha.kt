package com.mevi.pupfocus.dominio.sesiones

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.ciclo.Tramo

/** cuenta es null mientras la persona no dice si estuvo concentrada. */
data class SesionHecha(
    val id: String,
    val actividad: Actividad,
    val inicio: Long,
    val fin: Long,
    val minutos: Int,
    val cuenta: Boolean?,
)

/** Una sola sesión cuenta sin preguntar; con dos o más, Ramón pregunta. */
fun sesionesHechas(terminadas: List<Tramo>, actividad: Actividad): List<SesionHecha> = terminadas.map {
    SesionHecha(
        // Dos sesiones nunca empiezan en el mismo milisegundo.
        id = it.inicio.toString(),
        actividad = actividad,
        inicio = it.inicio,
        fin = it.fin,
        minutos = ((it.fin - it.inicio) / MINUTO_MS).toInt(),
        cuenta = if (terminadas.size == 1) true else null,
    )
}

interface RepositorioDeSesiones {
    fun leer(): List<SesionHecha>
    fun guardar(sesiones: List<SesionHecha>)
}
