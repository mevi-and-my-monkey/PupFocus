package com.mevi.pupfocus.rincon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.presentacion.rincon.EstadoRopa
import com.mevi.pupfocus.ramon.RamonSentado
import com.mevi.pupfocus.tema.Guinda
import com.mevi.pupfocus.tema.Tema

private val ParedDeDia = Color(0xFFF7DEA0)
private val ParedDeNoche = Color(0xFF33304E)

@Composable
fun PantallaRopa(
    estado: EstadoRopa,
    alTocar: (String) -> Unit,
    alRegresar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    EscenaYPanel(
        actual = Destino.RINCON,
        alElegir = alElegir,
        fondo = if (Tema.deNoche) ParedDeNoche else ParedDeDia,
        encabezado = {
            EncabezadoDelRincon("Su ropa", estado.detalle, izquierda = { FlechaAtras("Regresar", alRegresar) })
        },
        escena = { Probador(it) },
    ) {
        Opciones("La ropa se gana con días de racha", estado.prendas, siluetas = true, alTocar)
    }
}

/** Ramón de cuerpo entero sobre su tapete. Medidas del diseño, en dp; crece con la pantalla. */
@Composable
private fun Probador(modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val escala = minOf(maxHeight.value / ALTO, maxWidth.value / ANCHO)
        Box(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(y = 21.dp * escala)
                .requiredSize(252.dp * escala, 43.dp * escala)
                .background(Guinda, Ovalo),
        )
        RamonSentado(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(x = 10.dp * escala)
                .width(216.dp * escala),
        )
    }
}

private const val ANCHO = 320f

/** Ramón con gorro. */
private const val ALTO = 345f

private val Ovalo = GenericShape { tamano, _ -> addOval(Rect(Offset.Zero, tamano)) }
