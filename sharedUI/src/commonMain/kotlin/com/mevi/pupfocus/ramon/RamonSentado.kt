package com.mevi.pupfocus.ramon

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.allDrawableResources
import pupfocus.sharedui.generated.resources.ramon_cola_sentado
import pupfocus.sharedui.generated.resources.ramon_parpados
import pupfocus.sharedui.generated.resources.ramon_ropa_cabeza
import pupfocus.sharedui.generated.resources.ramon_ropa_gorro
import pupfocus.sharedui.generated.resources.ramon_ropa_lentes
import pupfocus.sharedui.generated.resources.ramon_ropa_torso

/** Ancho entre alto de Ramón sentado y saludando. */
const val PROPORCION_RAMON = 596f / 1000f

internal val Pies = TransformOrigin(0.5f, 1f)
internal val BaseDeLaCola = TransformOrigin(0.69f, 0.766f)
internal val SuaveEntradaYSalida = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val BrilloDeNoche = ColorFilter.colorMatrix(ColorMatrix().apply { setToScale(0.9f, 0.9f, 0.9f, 1f) })

/** Ramón, con su ropa, respira, mueve la cola y parpadea. Con "reducir movimiento" se queda quieto. */
@Composable
fun RamonSentado(modifier: Modifier = Modifier) {
    val atuendo = LocalAtuendo.current
    val gestos = if (movimientoReducido()) gestosQuietos() else gestosVivos()
    Box(
        modifier
            .aspectRatio(PROPORCION_RAMON)
            .esRamon()
            .graphicsLayer {
                transformOrigin = Pies
                scaleX = 1f + 0.008f * gestos.respiracion.value
                scaleY = 1f + 0.018f * gestos.respiracion.value
            },
    ) {
        Capa(
            Res.drawable.ramon_cola_sentado,
            Modifier.graphicsLayer {
                transformOrigin = BaseDeLaCola
                rotationZ = gestos.cola.value
            },
        )
        Capa(Res.drawable.ramon_ropa_torso)
        atuendo.cuello?.let { Capa(Res.allDrawableResources.getValue("ramon_ropa_$it")) }
        Capa(Res.drawable.ramon_ropa_cabeza)
        Capa(Res.drawable.ramon_parpados, Modifier.graphicsLayer { alpha = gestos.parpados.value })
        if (atuendo.lentes) Capa(Res.drawable.ramon_ropa_lentes)
        if (atuendo.gorro) Capa(Res.drawable.ramon_ropa_gorro)
    }
}

/** Lo que dicen los lectores de pantalla. */
internal fun Modifier.esRamon(): Modifier = semantics {
    contentDescription = "Ramón"
    role = Role.Image
}

@Composable
internal fun Capa(imagen: DrawableResource, modifier: Modifier = Modifier, tinte: ColorFilter? = null) {
    Image(
        painter = painterResource(imagen),
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        colorFilter = tinte ?: if (Tema.deNoche) BrilloDeNoche else null,
    )
}

/** respiracion y parpados van de 0 a 1; cola, en grados. Se leen al dibujar para no recomponer. */
private class Gestos(val respiracion: State<Float>, val cola: State<Float>, val parpados: State<Float>)

@Composable
private fun gestosQuietos(): Gestos = remember {
    Gestos(mutableFloatStateOf(0f), mutableFloatStateOf(0f), mutableFloatStateOf(0f))
}

@Composable
private fun gestosVivos(): Gestos {
    val transicion = rememberInfiniteTransition(label = "Ramón")
    return Gestos(
        respiracion = transicion.vaiven(desde = 0f, hasta = 1f, label = "respira"),
        cola = transicion.vaiven(desde = 4f, hasta = -13f, label = "cola"),
        parpados = transicion.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = 4_600
                    0f at 4_278 using LinearEasing
                    1f at 4_333 using LinearEasing
                    1f at 4_434 using LinearEasing
                    0f at 4_485 using LinearEasing
                },
            ),
            label = "parpadeo",
        ),
    )
}

/** ida en milisegundos, y regreso igual. Los 1.9 s son la cola del diseño y media respiración de 3.8 s. */
@Composable
internal fun InfiniteTransition.vaiven(
    desde: Float,
    hasta: Float,
    label: String,
    ida: Int = 1_900,
): State<Float> = animateFloat(
    initialValue = desde,
    targetValue = hasta,
    animationSpec = infiniteRepeatable(tween(ida, easing = SuaveEntradaYSalida), RepeatMode.Reverse),
    label = label,
)

/** Android pone la escala de animación en 0 al activar "quitar animaciones". */
@Composable
internal fun movimientoReducido(): Boolean =
    rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor == 0f
