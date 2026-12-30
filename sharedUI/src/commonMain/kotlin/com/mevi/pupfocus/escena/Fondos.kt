package com.mevi.pupfocus.escena

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import com.mevi.pupfocus.dominio.escena.Fondo
import com.mevi.pupfocus.tema.Noche
import com.mevi.pupfocus.tema.Tema

private class ColoresDelCielo(val nube: Color, val gota: Color, val ave: Color)

private val CieloDeDia = ColoresDelCielo(nube = Color(0xFFFBE2C4), gota = Color(0xFF6F9A95), ave = Color(0xBF2B1D18))
private val CieloDeNoche = ColoresDelCielo(nube = Color(0xFF33406A), gota = Color(0xFF8E9BC7), ave = Color(0xBFFFF0DA))
private val ColoresDeHojas = listOf(Color(0xFFE0732B), Color(0xFF7F9F72), Color(0xFFA33A4B), Color(0xFFD99A2B))
private val Rabito = Color(0x996B4630)
private val Luz = Color(0xFFFFE9A8)

/** El cielo va desde arriba de la pantalla hasta los botones. letras es hasta donde llegan los textos. En dp. */
private class Cielo(val ancho: Float, val alto: Float, val letras: Float, val colores: ColoresDelCielo) {
    /** Detrás de las letras casi se borra, para que siempre se lean. */
    fun opacidad(y: Float): Float = 0.27f + 0.73f * ((y - letras + 24f) / 24f).coerceIn(0f, 1f)
}

/** Va detrás del sillón. letras es lo que hay arriba de esta escena, en dp. */
@Composable
internal fun FondoVivo(fondo: Fondo, segundos: State<Float>, letras: () -> Float, modifier: Modifier = Modifier) {
    val colores = if (Tema.deNoche) CieloDeNoche else CieloDeDia
    Canvas(modifier) {
        val arriba = letras()
        val cielo = Cielo(size.width / density, size.height / density + arriba, arriba, colores)
        enDp(sube = arriba) {
            when (fondo) {
                Fondo.NUBES -> nubes(cielo, segundos.value, DeNubes)
                Fondo.HOJAS -> hojas(cielo, segundos.value)
                Fondo.LLUVIA -> {
                    lluvia(cielo, segundos.value)
                    nubes(cielo, segundos.value, DeLluvia)
                }
                Fondo.PAJARITOS -> pajaritos(cielo, segundos.value)
                Fondo.ESTRELLAS_FUGACES -> estrellas(cielo, segundos.value)
                Fondo.LUCIERNAGAS -> Unit
            }
        }
    }
}

/** Van delante de Ramón, a los lados. */
@Composable
internal fun Luciernagas(segundos: State<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        enDp {
            LugaresDeLuciernagas.forEachIndexed { i, (x, abajo) ->
                val pasa = vuelta(segundos.value + azar(i, 1) * 8f, 5f + azar(i, 2) * 3f)
                val centro = Offset(
                    x * size.width / density + Vuelo.first.en(pasa),
                    size.height / density - abajo + Vuelo.second.en(pasa),
                )
                val brillo = Brillo.en(pasa)
                drawCircle(Luz, radius = 8f, center = centro, alpha = 0.22f * brillo)
                drawCircle(Luz, radius = 2.8f, center = centro, alpha = brillo)
            }
        }
    }
}

private fun DrawScope.enDp(sube: Float = 0f, dibujo: DrawScope.() -> Unit) =
    withTransform({
        scale(this@enDp.density, this@enDp.density, Offset.Zero)
        translate(top = -sube)
    }) { dibujo() }

/** Siempre el mismo número para la misma pareja, de 0 a 1: así las dos apps se ven igual. */
private fun azar(i: Int, cual: Int): Float {
    val revuelto = (i + 1) * 7_919 + (cual + 1) * 104_729
    return ((revuelto xor (revuelto shr 5)) * 48_271L % 1_009) / 1_009f
}

private class Nube(val y: Float, val tamano: Float, val periodo: Float, val desfase: Float)

private val DeNubes = listOf(
    Nube(0.15f, 1.1f, 60f, 14f), Nube(0.37f, 0.8f, 46f, 30f), Nube(0.51f, 0.95f, 74f, 55f), Nube(0.27f, 0.6f, 52f, 4f),
)
private val DeLluvia = listOf(Nube(0.43f, 1.15f, 90f, 62f), Nube(0.13f, 0.9f, 80f, 22f))

private fun DrawScope.nubes(cielo: Cielo, t: Float, nubes: List<Nube>) = nubes.forEach { nube ->
    val x = -120f + (cielo.ancho + 130f) * vuelta(t + nube.desfase, nube.periodo)
    withTransform({
        translate(x, nube.y * cielo.alto)
        scale(nube.tamano, nube.tamano, Offset.Zero)
    }) {
        val color = cielo.colores.nube
        drawRoundRect(color, Offset(0f, 15f), Size(98f, 25f), CornerRadius(12.5f))
        drawCircle(color, 20f, Offset(38f, 20f))
        drawCircle(color, 14f, Offset(68f, 22f))
    }
}

private val Hoja = Path().apply {
    moveTo(0f, -11f)
    quadraticTo(11f, -3f, 0f, 12f)
    quadraticTo(-11f, -3f, 0f, -11f)
}

private fun DrawScope.hojas(cielo: Cielo, t: Float) = repeat(9) { i ->
    val periodo = 11f + azar(i, 3) * 6f
    val y = -30f + (cielo.alto + 30f) * vuelta(t + azar(i, 4) * 17f, periodo)
    val mece = vaiven(0f, 1f, ida = periodo / 4).en(t)
    withTransform({
        translate((i + 0.2f + azar(i, 5) * 0.6f) / 9 * cielo.ancho - 14f + 28f * mece, y)
        rotate(-35f + 85f * mece, Offset.Zero)
    }) {
        val opacidad = cielo.opacidad(y)
        drawPath(Hoja, ColoresDeHojas[i % ColoresDeHojas.size], alpha = opacidad)
        drawLine(Rabito, Offset(0f, -7f), Offset(0f, 16f), 1.4f, StrokeCap.Round, alpha = opacidad)
    }
}

private fun DrawScope.lluvia(cielo: Cielo, t: Float) {
    val gotas = (cielo.ancho / 12.6f).toInt()
    repeat(gotas) { i ->
        val cae = vuelta(t + azar(i, 6) * 2.3f, 1.5f + azar(i, 7) * 0.8f)
        val y = -30f + (cielo.alto + 30f) * cae
        val x = (i + 0.5f) * 12.6f + 12f - 32f * cae
        drawLine(
            cielo.colores.gota, Offset(x, y), Offset(x - 1.6f, y + 12f + azar(i, 8) * 7f), 2.2f, StrokeCap.Round,
            alpha = (0.45f + azar(i, 9) * 0.4f) * cielo.opacidad(y),
        )
    }
}

private class Ave(val abajoDeLasLetras: Float, val tamano: Float, val periodo: Float, val desfase: Float)

private val Aves = listOf(Ave(17f, 1f, 26f, 3f), Ave(37f, 0.7f, 26f, 1.8f), Ave(9f, 0.75f, 26f, 1f), Ave(87f, 0.85f, 34f, 31f))
private val Aleteo = vaiven(1f, -0.35f, ida = 0.7f)
private val Alas = Path().apply {
    moveTo(-15f, -8f)
    quadraticTo(-7f, -9f, 0f, 1f)
    quadraticTo(7f, -9f, 15f, -8f)
}

private fun DrawScope.pajaritos(cielo: Cielo, t: Float) = Aves.forEach { ave ->
    val avance = vuelta(t + ave.desfase, ave.periodo)
    withTransform({
        translate(-40f + (cielo.ancho + 80f) * avance, cielo.letras + ave.abajoDeLasLetras + 12f - 20f * avance)
        scale(ave.tamano, ave.tamano, Offset.Zero)
    }) {
        scale(1f, Aleteo.en(t + ave.desfase), Offset.Zero) {
            drawPath(Alas, cielo.colores.ave, style = Stroke(3.2f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.estrellas(cielo: Cielo, t: Float) {
    repeat(24) { i ->
        val titila = vaiven(1f, 0.25f, ida = 1.25f + azar(i, 10) * 1.25f, desfase = azar(i, 11) * 5f)
        val centro = Offset(azar(i, 12) * cielo.ancho, (0.06f + azar(i, 13) * 0.55f) * cielo.alto)
        drawCircle(Noche.texto, 1f + azar(i, 14) * 1.4f, centro, alpha = titila.en(t))
    }
    listOf(Triple(0.91f, 0.17f, 6f), Triple(0.67f, 0.40f, 1f)).forEach { (x, y, desfase) ->
        val opacidad = Fugaz.first.en(t + desfase)
        val lejos = Fugaz.second.en(t + desfase)
        val punta = Offset(x * cielo.ancho - 190f * lejos, y * cielo.alto + 95f * lejos)
        drawLine(Luz, punta, punta + Offset(46f, -23f), 2.5f, StrokeCap.Round, alpha = 0.6f * opacidad)
        drawCircle(Luz, 3f, punta, alpha = opacidad)
    }
}

/** Su opacidad y lo que ha recorrido. */
private val Fugaz = Pista(9f, 0f to 0f, 0.72f to 0f, 0.74f to 1f, 0.84f to 0f, 1f to 0f) to
    Pista(9f, 0f to 0f, 0.72f to 0f, 0.84f to 1f, 1f to 1f)

/** De 0 a 1 en el ancho, y dp desde los botones. */
private val LugaresDeLuciernagas = listOf(
    0.05f to 292f, 0.13f to 214f, 0.06f to 150f, 0.12f to 96f, 0.04f to 48f, 0.22f to 318f, 0.95f to 300f,
    0.84f to 330f, 0.97f to 196f, 0.88f to 168f, 0.95f to 118f, 0.90f to 60f, 0.55f to 338f,
)
private val Vuelo = Pista(1f, 0f to 0f, 0.5f to 12f, 1f to 0f) to Pista(1f, 0f to 0f, 0.5f to -18f, 1f to 0f)
private val Brillo = Pista(1f, 0f to 0.1f, 0.3f to 1f, 0.5f to 0.25f, 0.75f to 1f, 1f to 0.1f)
