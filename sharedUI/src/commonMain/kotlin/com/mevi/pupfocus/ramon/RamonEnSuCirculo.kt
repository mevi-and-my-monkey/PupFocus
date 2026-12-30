package com.mevi.pupfocus.ramon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.tema.Tema

/**
 * Medidas del diseño, en dp, desde el centro de abajo; hacia abajo es positivo.
 * alto es lo que ocupa la escena: con menos espacio, todo se encoge.
 */
enum class EnCirculo(
    internal val alto: Float,
    internal val circulo: Float,
    internal val circuloAbajo: Float,
    internal val anchoDeRamon: Float,
    internal val derecha: Float,
    internal val abajo: Float,
    internal val ramon: @Composable (Modifier) -> Unit,
) {
    SALUDA(246f, 242f, 23f, 202f, 13f, 57f, { RamonSaluda(it) }),
    BIENVENIDA(277f, 228f, -56f, 212f, 0f, 37f, { RamonSaluda(it) }),
    PASO(266f, 248f, -15f, 255f, 0f, 46f, { RamonSentado(it) }),
    CELEBRA(323f, 260f, -63f, 240f, -1f, 10f, { RamonCelebra(it) }),
    AL_VOLVER(209f, 196f, -13f, 197f, 3f, 51f, { RamonSentado(it) }),
}

private const val ANCHO_DEL_DISENO = 320f

/** Con crece, se agranda junto con el ancho de la pantalla. */
@Composable
fun RamonEnSuCirculo(encuadre: EnCirculo, modifier: Modifier = Modifier, crece: Boolean = false) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val maxima = if (crece) maxWidth.value / ANCHO_DEL_DISENO else 1f
        val escala = (maxHeight.value / encuadre.alto).coerceIn(0f, maxima)
        Box(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(y = encuadre.circuloAbajo.dp * escala)
                .requiredSize(encuadre.circulo.dp * escala)
                .background(Tema.colores.halo, CircleShape),
        )
        encuadre.ramon(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(x = encuadre.derecha.dp * escala, y = encuadre.abajo.dp * escala)
                .width(encuadre.anchoDeRamon.dp * escala),
        )
    }
}
