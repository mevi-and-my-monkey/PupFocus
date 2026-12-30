package com.mevi.pupfocus.componentes

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** El hueco de algo que todavía no se gana. */
fun Modifier.orillaPunteada(color: Color, grosor: Dp = 2.dp, esquina: Dp = 0.dp): Modifier = drawBehind {
    val ancho = grosor.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(ancho / 2, ancho / 2),
        size = Size(size.width - ancho, size.height - ancho),
        cornerRadius = CornerRadius(esquina.toPx()),
        style = Stroke(ancho, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
}
