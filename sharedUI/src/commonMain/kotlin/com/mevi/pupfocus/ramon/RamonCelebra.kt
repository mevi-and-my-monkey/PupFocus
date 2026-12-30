package com.mevi.pupfocus.ramon

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ramon_cola_celebra
import pupfocus.sharedui.generated.resources.ramon_cuerpo_celebra

private val AltoDelBrinco = 22.dp

/** Dos brincos cada 3 segundos y la cola muy rápida. Con "reducir movimiento" se queda quieto. */
@Composable
fun RamonCelebra(modifier: Modifier = Modifier) {
    val fiesta = if (movimientoReducido()) fiestaQuieta() else fiestaViva()
    Box(
        modifier
            .aspectRatio(PROPORCION_RAMON)
            .esRamon()
            .graphicsLayer {
                transformOrigin = Pies
                translationY = -AltoDelBrinco.toPx() * fiesta.brinco.value
                scaleX = fiesta.ancho.value
                scaleY = fiesta.alto.value
            },
    ) {
        Capa(
            Res.drawable.ramon_cola_celebra,
            Modifier.graphicsLayer {
                transformOrigin = BaseDeLaCola
                rotationZ = fiesta.cola.value
            },
        )
        Capa(Res.drawable.ramon_cuerpo_celebra)
    }
}

/** brinco va de 0 a 1; ancho y alto son su estirón, y cola, los grados. */
private class Fiesta(
    val brinco: State<Float>,
    val ancho: State<Float>,
    val alto: State<Float>,
    val cola: State<Float>,
)

@Composable
private fun fiestaQuieta(): Fiesta = remember {
    Fiesta(mutableFloatStateOf(0f), mutableFloatStateOf(1f), mutableFloatStateOf(1f), mutableFloatStateOf(0f))
}

@Composable
private fun fiestaViva(): Fiesta {
    val transicion = rememberInfiniteTransition(label = "Ramón")
    return Fiesta(
        brinco = transicion.dosBrincos(0f, seAgacha = 0f, arriba = 1f, alCaer = 0f, label = "brinco"),
        ancho = transicion.dosBrincos(1f, seAgacha = 1.04f, arriba = 0.98f, alCaer = 1.03f, label = "ancho"),
        alto = transicion.dosBrincos(1f, seAgacha = 0.95f, arriba = 1.03f, alCaer = 0.97f, label = "alto"),
        cola = transicion.vaiven(desde = 4f, hasta = -13f, label = "cola", ida = 160),
    )
}

@Composable
private fun InfiniteTransition.dosBrincos(
    quieto: Float,
    seAgacha: Float,
    arriba: Float,
    alCaer: Float,
    label: String,
): State<Float> = animateFloat(
    initialValue = quieto,
    targetValue = quieto,
    animationSpec = infiniteRepeatable(
        keyframes {
            durationMillis = 3_000
            quieto at 0 using SuaveEntradaYSalida
            seAgacha at 150 using SuaveEntradaYSalida
            arriba at 390 using SuaveEntradaYSalida
            alCaer at 600 using SuaveEntradaYSalida
            seAgacha at 750 using SuaveEntradaYSalida
            arriba at 990 using SuaveEntradaYSalida
            alCaer at 1_200 using SuaveEntradaYSalida
            quieto at 1_320
        },
    ),
    label = label,
)
