package com.mevi.pupfocus.ramon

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ramon_saluda

/** Ramón saluda meciéndose. Con "reducir movimiento" se queda quieto. */
@Composable
fun RamonSaluda(modifier: Modifier = Modifier) {
    val giro = if (movimientoReducido()) remember { mutableFloatStateOf(0f) } else saludo()
    Box(
        modifier
            .aspectRatio(PROPORCION_RAMON)
            .semantics {
                contentDescription = "Ramón"
                role = Role.Image
            }
            .graphicsLayer {
                transformOrigin = Pies
                rotationZ = giro.value
            },
    ) {
        Capa(Res.drawable.ramon_saluda)
    }
}

@Composable
private fun saludo(): State<Float> = rememberInfiniteTransition(label = "Ramón").animateFloat(
    initialValue = 0f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
        keyframes {
            durationMillis = 4_500
            0f at 900 using SuaveEntradaYSalida
            -6f at 1_440 using SuaveEntradaYSalida
            -6f at 2_070 using SuaveEntradaYSalida
            5f at 2_610 using SuaveEntradaYSalida
            5f at 3_150 using SuaveEntradaYSalida
            0f at 3_600
        },
    ),
    label = "saludo",
)
