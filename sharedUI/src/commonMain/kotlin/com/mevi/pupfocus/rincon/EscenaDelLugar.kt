package com.mevi.pupfocus.rincon

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.componentes.imagen
import com.mevi.pupfocus.dominio.premios.Lugar
import com.mevi.pupfocus.presentacion.rincon.EstadoRincon
import com.mevi.pupfocus.ramon.EnSuCama
import com.mevi.pupfocus.ramon.RamonCelebra
import com.mevi.pupfocus.ramon.RamonDuerme
import com.mevi.pupfocus.ramon.RamonSentado
import com.mevi.pupfocus.ramon.respiraDormido
import com.mevi.pupfocus.tema.Tema

private const val ANCHO = 320f
private const val ALTO = 336f

/** Lo que la escena sigue debajo del panel, para verse en sus esquinas redondas. */
private val BajoElPanel = 10.dp

/**
 * La escena mide 320 × 336 dp y crece hasta llenar el ancho, apoyada abajo.
 * Con poco alto se encoge: el fondo se estira a los lados y los objetos quedan al centro.
 */
@Composable
fun EscenaDelLugar(estado: EstadoRincon, modifier: Modifier = Modifier) {
    val fondo = estado.lugar.fondo()
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val escala = minOf(maxWidth.value / ANCHO, (maxHeight + BajoElPanel).value / ALTO)
        // Debajo de la escena, lo que asoma en las esquinas del panel.
        Box(Modifier.fillMaxWidth().height(40.dp).offset(y = 40.dp).background(fondo.piso))
        Image(
            painter = imagen("lugar", "${estado.lugar.name.lowercase()}_${if (Tema.deNoche) "noche" else "dia"}"),
            contentDescription = null,
            modifier = Modifier.offset(y = BajoElPanel).fillMaxWidth().height(ALTO.dp * escala),
            contentScale = ContentScale.FillBounds,
        )
        Box(Modifier.offset(y = BajoElPanel).requiredSize(ANCHO.dp * escala, ALTO.dp * escala)) {
            if (estado.cerrado) Siluetas(estado.detras) else Habitado(estado, escala)
        }
    }
}

@Composable
private fun BoxScope.Habitado(estado: EstadoRincon, escala: Float) {
    estado.detras.forEach { Objeto(it) }
    when (estado.lugar) {
        Lugar.SALA -> RamonDuerme(enSuLugar(62f, 162f, 196f, escala))
        // La cobija sube y baja con él.
        Lugar.RECAMARA -> Box(Modifier.fillMaxSize().respiraDormido(EnSuCama)) {
            RamonDuerme(enSuLugar(62f, 158f, 196f, escala), respira = false)
            estado.delante.forEach { Objeto(it) }
        }
        Lugar.COCINA -> RamonSentado(enSuLugar(72f, 20f, 170f, escala))
        Lugar.PATIO -> RamonCelebra(enSuLugar(66f, 20f, 170f, escala))
    }
}

/** Medidas de la guía, en dp de la escena. */
private fun BoxScope.enSuLugar(izquierda: Float, arriba: Float, ancho: Float, escala: Float): Modifier {
    fun Float.aEscala(): Dp = dp * escala
    return Modifier.align(Alignment.TopStart).offset(izquierda.aEscala(), arriba.aEscala()).width(ancho.aEscala())
}

@Composable
private fun Siluetas(objetos: List<String>) {
    // Se juntan antes de aclararlas, para que no se noten donde se enciman.
    Box(Modifier.fillMaxSize().graphicsLayer(alpha = 0.2f, compositingStrategy = CompositingStrategy.Offscreen)) {
        objetos.forEach { Objeto(it, ColorFilter.tint(Color.Black)) }
    }
}

@Composable
private fun Objeto(id: String, filtro: ColorFilter? = null) = Image(
    painter = imagen("objeto", id),
    contentDescription = null,
    modifier = Modifier.fillMaxSize(),
    colorFilter = filtro,
)

/** Los colores de la orilla de cada imagen, para que siga más allá de ella. */
private class Fondo(val pared: Color, val piso: Color)

/** Sigue arriba de la escena, detrás del encabezado. */
@Composable
fun Lugar.pared(): Color = fondo().pared

@Composable
private fun Lugar.fondo(): Fondo {
    val (dia, noche) = when (this) {
        Lugar.SALA -> Fondo(Color(0xFFF4C9A3), Color(0xFFD29A6B)) to Fondo(Color(0xFF1D2742), Color(0xFF493948))
        Lugar.RECAMARA -> Fondo(Color(0xFFC8D5D9), Color(0xFFD29A6B)) to Fondo(Color(0xFF2A334F), Color(0xFF493948))
        Lugar.COCINA -> Fondo(Color(0xFFF8DFA0), Color(0xFFE3B98C)) to Fondo(Color(0xFF33304F), Color(0xFF463A4C))
        Lugar.PATIO -> Fondo(Color(0xFFBEE0E9), Color(0xFF8DB37A)) to Fondo(Color(0xFF141D3A), Color(0xFF2B4E47))
    }
    return if (Tema.deNoche) noche else dia
}
