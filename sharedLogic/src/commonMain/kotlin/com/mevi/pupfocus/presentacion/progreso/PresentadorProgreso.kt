package com.mevi.pupfocus.presentacion.progreso

import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.premios.Retrato
import com.mevi.pupfocus.dominio.premios.retratosGanados
import com.mevi.pupfocus.dominio.progreso.minutosDeLaSemana
import com.mevi.pupfocus.presentacion.texto.DIAS
import com.mevi.pupfocus.presentacion.texto.LETRAS_DE_LOS_DIAS
import com.mevi.pupfocus.presentacion.texto.contar
import com.mevi.pupfocus.presentacion.texto.duracionDe

sealed interface EstadoProgreso

/** El primer día, sin ninguna sesión. */
data object ProgresoVacio : EstadoProgreso

/** retratos son los ganados; faltan, los huecos que quedan. */
data class ProgresoConSesiones(
    val racha: String,
    val tiempo: String,
    val semana: List<DiaDeLaSemana>,
    val retratos: List<RetratoGanado>,
    val faltan: List<RetratoPendiente>,
    val cuantos: String,
) : EstadoProgreso

/** altura va de 0 a 1, donde 1 es el mejor día. hablado es para los lectores de pantalla. */
data class DiaDeLaSemana(val letra: String, val altura: Float, val hablado: String)

sealed interface LugarDeRetrato

data class RetratoGanado(val id: String, val descripcion: String) : LugarDeRetrato

/** La meta va en dos renglones: "Racha de" y "10 días". hablado es para los lectores de pantalla. */
data class RetratoPendiente(val meta: String, val cuanto: String) : LugarDeRetrato {
    val hablado: String get() = "Falta un retrato: ${meta.lowercase()} $cuanto"
}

class PresentadorProgreso(private val registro: RegistroDeSesiones, private val calendario: Calendario) {
    fun estado(ahora: Long): EstadoProgreso {
        val hechas = registro.hechas()
        if (hechas.isEmpty()) return ProgresoVacio
        val minutos = minutosDeLaSemana(hechas, calendario.diaDe(ahora), calendario)
        val ganados = retratosGanados(hechas.size, hechas.any { it.cierraCiclo }, registro.mejorRacha())
        return ProgresoConSesiones(
            racha = contar(registro.diasDeRacha(ahora).toLong(), "día"),
            tiempo = duracionDe(minutos.sum()),
            semana = semana(minutos),
            retratos = ganados.map { RetratoGanado(it.name.lowercase(), it.descripcion()) },
            faltan = (Retrato.entries - ganados.toSet()).map { it.pendiente() },
            cuantos = "${ganados.size} / ${Retrato.entries.size}",
        )
    }

    private fun semana(minutos: List<Int>): List<DiaDeLaSemana> {
        val mejor = minutos.max().coerceAtLeast(1)
        return minutos.mapIndexed { i, delDia ->
            DiaDeLaSemana(
                letra = LETRAS_DE_LOS_DIAS[i],
                // Un día con poco tiempo también debe verse.
                altura = if (delDia == 0) 0f else (delDia.toFloat() / mejor).coerceAtLeast(ALTURA_MINIMA),
                hablado = "${DIAS[i]}, ${duracionDe(delDia)}",
            )
        }
    }

    private fun Retrato.descripcion(): String = when (this) {
        Retrato.GORRO -> "Ramón con gorro"
        Retrato.CORBATA -> "Ramón con corbata"
        Retrato.RISA -> "Ramón riendo"
        Retrato.PALIACATE -> "Ramón con paliacate"
        Retrato.DORMIDO -> "Ramón dormido"
        Retrato.LENTES -> "Ramón con lentes"
    }

    private fun Retrato.pendiente(): RetratoPendiente = when (this) {
        Retrato.RISA -> RetratoPendiente("Tu primera", "sesión")
        Retrato.DORMIDO -> RetratoPendiente("Un ciclo", "completo")
        else -> RetratoPendiente("Racha de", contar((prenda?.racha ?: 0).toLong(), "día"))
    }

    private companion object {
        const val ALTURA_MINIMA = 0.06f
    }
}
