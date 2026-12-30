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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.objeto_camagris
import pupfocus.sharedui.generated.resources.objeto_cobija
import pupfocus.sharedui.generated.resources.ramon_duerme

private const val PROPORCION_DORMIDO = 1000f / 687f

/**
 * Ramón dormido, respirando despacio. Con "reducir movimiento" se queda quieto.
 * respira es false cuando lo mueve su escena, para que suba junto con la cobija.
 */
@Composable
fun RamonDuerme(modifier: Modifier = Modifier, respira: Boolean = true) {
    val dormido = modifier.aspectRatio(PROPORCION_DORMIDO).esRamon()
    Box(if (respira) dormido.respiraDormido() else dormido) { Capa(Res.drawable.ramon_duerme) }
}

/** El mismo, en su cama gris y con cobija. Es la escena de la recámara, de 320 × 336 dp, recortada a la cama. */
@Composable
fun RamonEnSuCama(modifier: Modifier = Modifier) {
    Box(modifier.requiredSize(320.dp, 144.dp)) {
        Box(Modifier.requiredSize(320.dp, 336.dp).offset(y = (-75).dp)) {
            Capa(Res.drawable.objeto_camagris)
            // La cobija sube y baja con él.
            Box(Modifier.fillMaxSize().respiraDormido(EnSuCama)) {
                RamonDuerme(Modifier.align(Alignment.TopStart).offset(62.dp, 158.dp).width(196.dp), respira = false)
                Capa(Res.drawable.objeto_cobija)
            }
        }
    }
}

/** Donde Ramón toca la cama, en la escena de la recámara. */
internal val EnSuCama = TransformOrigin(0.5f, 0.87f)

@Composable
internal fun Modifier.respiraDormido(apoyo: TransformOrigin = Pies): Modifier {
    val aire = suenio()
    return graphicsLayer {
        transformOrigin = apoyo
        scaleX = 1f + 0.012f * aire.value
        scaleY = 1f + 0.03f * aire.value
    }
}

/** De 0 a 1 y de regreso, en 4.8 segundos. */
@Composable
private fun suenio(): State<Float> = if (movimientoReducido()) {
    remember { mutableFloatStateOf(0f) }
} else {
    rememberInfiniteTransition(label = "Ramón").vaiven(desde = 0f, hasta = 1f, label = "duerme", ida = 2_400)
}
