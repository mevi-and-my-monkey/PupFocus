package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.presentacion.texto.Tiempo

sealed interface EstadoInicio

data class EstadoAntesDeEmpezar(
    val actividades: List<OpcionDeActividad>,
    val minutos: Int,
    val puedeRestar: Boolean,
    val puedeSumar: Boolean,
    val resumen: String,
    val terminaEn: Long,
) : EstadoInicio

data object EstadoPermisoDeAvisos : EstadoInicio

data class EstadoSesionCompleta(val avance: String, val descanso: Tiempo, val premio: Premio?) : EstadoInicio

data class Premio(val id: String, val nombre: String)

data class EstadoDescansoCorto(val tiempo: Tiempo, val sigue: String) : EstadoInicio

data class EstadoDescansoLargo(val tiempo: Tiempo, val sesiones: Int) : EstadoInicio

fun terminasA(hora: String): String =
    if (hora.substringBefore(':').toIntOrNull() == 1) "Terminas a la " else "Terminas a las "

data class OpcionDeActividad(val actividad: Actividad, val nombre: String, val elegida: Boolean)
