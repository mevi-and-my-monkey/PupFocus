package com.mevi.pupfocus.ramon

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.objeto_camagris
import pupfocus.sharedui.generated.resources.objeto_cobija
import pupfocus.sharedui.generated.resources.ramon_duerme

private const val PROPORCION_DORMIDO = 1000f / 687f

/** Ramón dormido, respirando despacio. Con "reducir movimiento" se queda quieto. */
@Composable
fun RamonDuerme(modifier: Modifier = Modifier) {
    val aire = suenio()
    Box(
        modifier.aspectRatio(PROPORCION_DORMIDO).esRamon().graphicsLayer {
            transformOrigin = Pies
            inflar(aire.value)
        },
    ) { Capa(Res.drawable.ramon_duerme) }
}

/** El mismo, en su cama gris y con cobija. Es la escena de la recámara, de 320 × 336 dp, recortada a la cama. */
@Composable
fun RamonEnSuCama(modifier: Modifier = Modifier) {
    val aire = suenio()
    Box(modifier.requiredSize(320.dp, 144.dp).esRamon()) {
        Box(Modifier.requiredSize(320.dp, 336.dp).offset(y = (-75).dp)) {
            Capa(Res.drawable.objeto_camagris)
            // La cobija sube y baja con él.
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.87f)
                    inflar(aire.value)
                },
            ) {
                Box(Modifier.align(Alignment.TopStart).offset(62.dp, 158.dp).width(196.dp).aspectRatio(PROPORCION_DORMIDO)) {
                    Capa(Res.drawable.ramon_duerme)
                }
                Capa(Res.drawable.objeto_cobija)
            }
        }
    }
}

private fun GraphicsLayerScope.inflar(aire: Float) {
    scaleX = 1f + 0.012f * aire
    scaleY = 1f + 0.03f * aire
}

/** De 0 a 1 y de regreso, en 4.8 segundos. */
@Composable
private fun suenio(): State<Float> = if (movimientoReducido()) {
    remember { mutableFloatStateOf(0f) }
} else {
    rememberInfiniteTransition(label = "Ramón").vaiven(desde = 0f, hasta = 1f, label = "duerme", ida = 2_400)
}
