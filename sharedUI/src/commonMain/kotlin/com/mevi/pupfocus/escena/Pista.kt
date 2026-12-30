package com.mevi.pupfocus.escena

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import com.mevi.pupfocus.ramon.SuaveEntradaYSalida
import com.mevi.pupfocus.ramon.movimientoReducido

/** Un valor que se repite cada periodo, en segundos. Los puntos van de 0 a 1 dentro del periodo. */
internal class Pista(
    private val periodo: Float,
    private vararg val puntos: Pair<Float, Float>,
    private val desfase: Float = 0f,
    private val ritmo: Easing = SuaveEntradaYSalida,
) {
    fun en(segundos: Float): Float {
        val avance = vuelta(segundos + desfase, periodo)
        val sigue = puntos.indexOfFirst { it.first > avance }
        if (sigue == -1) return puntos.last().second
        if (sigue == 0) return puntos.first().second
        val (inicio, desde) = puntos[sigue - 1]
        val (fin, hasta) = puntos[sigue]
        return desde + (hasta - desde) * ritmo.transform((avance - inicio) / (fin - inicio))
    }
}

/** Va de un valor a otro y regresa. */
internal fun vaiven(desde: Float, hasta: Float, ida: Float, desfase: Float = 0f) =
    Pista(ida * 2, 0f to desde, 0.5f to hasta, 1f to desde, desfase = desfase)

/** Qué parte del periodo ha pasado, de 0 a 1. */
internal fun vuelta(segundos: Float, periodo: Float): Float = (segundos / periodo).mod(1f)

/** En este segundo todo se ve completo: así se queda con "reducir movimiento". */
private const val DONDE_EMPIEZA = 3f

/** Unas 30 veces por segundo: la pantalla queda abierta mucho rato y así gasta menos batería. */
private const val ENTRE_CUADROS_NS = 30_000_000L

/** Los segundos de la escena. En pausa se detienen y después siguen desde ahí. */
@Composable
internal fun segundosDeLaEscena(enMarcha: Boolean): State<Float> {
    val segundos = remember { mutableFloatStateOf(DONDE_EMPIEZA) }
    if (enMarcha && !movimientoReducido()) {
        LaunchedEffect(Unit) {
            var antes = withFrameNanos { it }
            while (true) {
                withFrameNanos {
                    if (it - antes >= ENTRE_CUADROS_NS) {
                        segundos.floatValue += (it - antes) / 1_000_000_000f
                        antes = it
                    }
                }
            }
        }
    }
    return segundos
}
