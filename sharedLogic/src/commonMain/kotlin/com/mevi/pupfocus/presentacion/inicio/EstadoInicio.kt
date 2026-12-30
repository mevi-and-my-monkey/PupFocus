package com.mevi.pupfocus.presentacion.inicio

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.presentacion.texto.Tiempo

/** Lo que muestra Inicio: antes de empezar, el permiso o el momento del ciclo en curso. */
sealed interface EstadoInicio

data class EstadoAntesDeEmpezar(
    val actividades: List<OpcionDeActividad>,
    val minutos: Int,
    val puedeRestar: Boolean,
    val puedeSumar: Boolean,
    val resumen: String,
    /** Hora en milisegundos; cada teléfono la escribe con su formato de 12 o 24 horas. */
    val terminaEn: Long,
) : EstadoInicio

/** Ramón pregunta si puede avisar, la primera vez que se toca "Empezar". */
data object EstadoPermisoDeAvisos : EstadoInicio

/**
 * Al terminar una sesión con la app abierta. Dice cuántas lleva y que el descanso ya empezó.
 * premio es null cuando no toca ninguno.
 */
data class EstadoSesionCompleta(val avance: String, val descanso: Tiempo, val premio: Premio?) : EstadoInicio

/** id es el del objeto, para encontrar su imagen. */
data class Premio(val id: String, val nombre: String)

data class EstadoDescansoCorto(val tiempo: Tiempo, val sigue: String) : EstadoInicio

/** Lleva una huella por cada sesión del ciclo que se completó. */
data class EstadoDescansoLargo(val tiempo: Tiempo, val sesiones: Int) : EstadoInicio

/** Va antes de la hora ya escrita por el teléfono: "a la 1:00", pero "a las 11:36". */
fun terminasA(hora: String): String =
    if (hora.substringBefore(':').toIntOrNull() == 1) "Terminas a la " else "Terminas a las "

data class OpcionDeActividad(val actividad: Actividad, val nombre: String, val elegida: Boolean)
