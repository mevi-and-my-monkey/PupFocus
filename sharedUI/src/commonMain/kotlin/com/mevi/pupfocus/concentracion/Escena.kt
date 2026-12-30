package com.mevi.pupfocus.concentracion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.ramon.RamonSentado
import com.mevi.pupfocus.tema.Noche
import com.mevi.pupfocus.tema.Tema

private val SombraDeLuna = Color(0xFFD6C89A)

/** Alto que ocupa Ramón a tamaño de diseño; con menos espacio, toda la escena se encoge. */
private const val ALTO_DE_RAMON = 325f

/** El sillón sigue debajo del panel para verse en sus esquinas redondas. */
private val BajoElPanel = 26.dp

/** Sol o luna, sillón y Ramón. Todo se apoya abajo: en pantallas altas crece el espacio de arriba. */
@Composable
fun EscenaDeRamon(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val ancho = maxWidth
        val escala = (maxHeight.value / ALTO_DE_RAMON).coerceIn(0f, 1f)
        Astro(Modifier.offset(x = 113.dp * escala, y = (-210).dp * escala).requiredSize(74.dp * escala))
        Box(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(y = BajoElPanel)
                .width(ancho)
                .height(201.dp * escala + BajoElPanel)
                .background(Tema.colores.verdeOscuro, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
        )
        RamonSentado(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(x = (-3).dp * escala, y = 3.dp * escala)
                .width(276.dp * escala),
        )
    }
}

@Composable
private fun Astro(modifier: Modifier) {
    val sol = Tema.colores.sol
    val deNoche = Tema.deNoche
    Canvas(modifier) {
        if (!deNoche) {
            drawCircle(sol)
        } else {
            val luna = Path().apply { addOval(Rect(Offset.Zero, size)) }
            clipPath(luna) {
                drawRect(SombraDeLuna)
                drawCircle(sol, center = center - Offset(size.width * 0.18f, size.height * 0.08f))
            }
        }
    }
}

/** Posición en la pantalla, de 0 a 1, y radio en dp. */
private val PosicionesDeEstrellas = listOf(
    Triple(0.50f, 0.130f, 1.6f),
    Triple(0.88f, 0.282f, 2.2f),
    Triple(0.12f, 0.314f, 1.8f),
    Triple(0.08f, 0.456f, 2.2f),
)

@Composable
fun Estrellas(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        PosicionesDeEstrellas.forEach { (x, y, radio) ->
            drawCircle(Noche.texto, radio.dp.toPx(), Offset(size.width * x, size.height * y))
        }
    }
}
