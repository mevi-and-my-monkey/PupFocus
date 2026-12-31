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

internal fun vaiven(desde: Float, hasta: Float, ida: Float, desfase: Float = 0f) =
    Pista(ida * 2, 0f to desde, 0.5f to hasta, 1f to desde, desfase = desfase)

internal fun vuelta(segundos: Float, periodo: Float): Float = (segundos / periodo).mod(1f)

private const val DONDE_EMPIEZA = 3f

private const val ENTRE_CUADROS_NS = 30_000_000L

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
