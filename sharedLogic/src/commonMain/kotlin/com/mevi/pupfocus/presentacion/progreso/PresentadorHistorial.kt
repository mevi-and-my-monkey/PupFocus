package com.mevi.pupfocus.presentacion.progreso

import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.progreso.Bloque
import com.mevi.pupfocus.dominio.progreso.historialDe
import com.mevi.pupfocus.presentacion.texto.contar
import com.mevi.pupfocus.presentacion.texto.duracionDe
import com.mevi.pupfocus.presentacion.texto.nombre
import com.mevi.pupfocus.presentacion.texto.nombreDelDia

data class EstadoHistorial(val filtros: List<Filtro>, val dias: List<DiaDelHistorial>)

/** Sin actividad es "Todo". */
data class Filtro(val actividad: Actividad?, val nombre: String, val elegido: Boolean)

data class DiaDelHistorial(val dia: Long, val nombre: String, val total: String, val bloques: List<BloqueDelHistorial>)

/** inicio en milisegundos; cada teléfono lo escribe con su formato de 12 o 24 horas. */
data class BloqueDelHistorial(
    val actividad: Actividad,
    val nombre: String,
    val inicio: Long,
    val sesiones: String,
    val duracion: String,
)

class PresentadorHistorial(private val registro: RegistroDeSesiones, private val calendario: Calendario) {
    private var elegida: Actividad? = null

    fun estado(ahora: Long): EstadoHistorial {
        val hoy = calendario.diaDe(ahora)
        val sesiones = registro.hechas().filter { elegida == null || it.actividad == elegida }
        return EstadoHistorial(
            filtros = (listOf(null) + Actividad.entries).map { Filtro(it, it?.nombre() ?: "Todo", it == elegida) },
            dias = historialDe(sesiones, calendario).map { delDia ->
                DiaDelHistorial(
                    dia = delDia.dia,
                    nombre = nombreDelDia(delDia.dia, hoy),
                    total = contarSesiones(delDia.bloques.sumOf { it.sesiones.size }),
                    bloques = delDia.bloques.map(::bloque),
                )
            },
        )
    }

    fun filtrar(actividad: Actividad?) {
        elegida = actividad
    }

    private fun bloque(bloque: Bloque) = BloqueDelHistorial(
        actividad = bloque.actividad,
        nombre = bloque.actividad.nombre(),
        inicio = bloque.inicio,
        sesiones = contarSesiones(bloque.sesiones.size),
        duracion = duracionDe(bloque.minutos),
    )

    private fun contarSesiones(cantidad: Int) = contar(cantidad.toLong(), "sesión", "sesiones")
}
