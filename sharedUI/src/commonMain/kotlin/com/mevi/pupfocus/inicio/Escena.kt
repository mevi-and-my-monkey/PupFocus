package com.mevi.pupfocus.inicio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.dominio.escena.Escena
import com.mevi.pupfocus.dominio.escena.Fondo
import com.mevi.pupfocus.escena.ALTO_DEL_DISENO
import com.mevi.pupfocus.escena.DONDE_EMPIEZA_EL_PANEL
import com.mevi.pupfocus.escena.FondoVivo
import com.mevi.pupfocus.escena.Luciernagas
import com.mevi.pupfocus.escena.RamonEnPose
import com.mevi.pupfocus.escena.segundosDeLaEscena
import com.mevi.pupfocus.ramon.RamonSentado
import com.mevi.pupfocus.ramon.esRamon
import com.mevi.pupfocus.tema.Noche
import com.mevi.pupfocus.tema.Tema

private val SombraDeLuna = Color(0xFFD6C89A)

/**
 * Medidas del diseño, en dp, desde el centro de abajo.
 * alto es lo que asoma Ramón: con menos espacio, toda la escena se encoge.
 */
enum class Encuadre(
    internal val alto: Float,
    internal val anchoDeRamon: Float,
    internal val derecha: Float,
    internal val bajoElPanel: Float,
    internal val sillon: Float,
    internal val conAstro: Boolean,
) {
    CONCENTRACION(alto = 325f, anchoDeRamon = 276f, derecha = -3f, bajoElPanel = 3f, sillon = 201f, conAstro = true),
    ANTES_DE_EMPEZAR(alto = 212f, anchoDeRamon = 203f, derecha = 10f, bajoElPanel = 33f, sillon = 124f, conAstro = false),
}

/** El sillón sigue debajo del panel para verse en sus esquinas redondas. */
private val SillonBajoElPanel = 26.dp

/** Sol o luna, sillón y Ramón. Todo se apoya abajo: en pantallas altas crece el espacio de arriba. */
@Composable
fun EscenaDeRamon(encuadre: Encuadre, modifier: Modifier = Modifier) =
    EscenaConSillon(encuadre, modifier) { escala ->
        RamonSentado(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(x = encuadre.derecha.dp * escala, y = encuadre.bajoElPanel.dp * escala)
                .width(encuadre.anchoDeRamon.dp * escala),
        )
    }

/** La misma, con lo que le tocó a esta sesión. En pausa todo se detiene. */
@Composable
fun EscenaDeLaSesion(escena: Escena, enPausa: Boolean, modifier: Modifier = Modifier) {
    val segundos = segundosDeLaEscena(enMarcha = !enPausa)
    val fondo = if (Tema.deNoche) escena.deNoche else escena.deDia
    val densidad = LocalDensity.current.density
    var arriba by remember { mutableFloatStateOf(0f) }
    EscenaConSillon(
        Encuadre.CONCENTRACION,
        modifier.esRamon().onGloballyPositioned { arriba = it.positionInRoot().y / densidad },
        fondo = { FondoVivo(fondo, segundos, letras = { arriba }, Modifier.matchParentSize()) },
    ) { escala ->
        RamonEnPose(
            escena.pose, segundos, enPausa, escala,
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(y = (ALTO_DEL_DISENO - DONDE_EMPIEZA_EL_PANEL).dp * escala),
        )
        if (fondo == Fondo.LUCIERNAGAS) Luciernagas(segundos, Modifier.matchParentSize())
    }
}

@Composable
private fun EscenaConSillon(
    encuadre: Encuadre,
    modifier: Modifier,
    fondo: @Composable BoxScope.() -> Unit = {},
    ramon: @Composable BoxScope.(escala: Float) -> Unit,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val ancho = maxWidth
        val escala = (maxHeight.value / encuadre.alto).coerceIn(0f, 1f)
        if (encuadre.conAstro) {
            Astro(Modifier.offset(x = 113.dp * escala, y = (-210).dp * escala).requiredSize(74.dp * escala))
        }
        fondo()
        Box(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(y = SillonBajoElPanel)
                .width(ancho)
                .height(encuadre.sillon.dp * escala + SillonBajoElPanel)
                .background(Tema.colores.verdeOscuro, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
        )
        ramon(escala)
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
