package com.mevi.pupfocus.progreso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.orillaPunteada
import com.mevi.pupfocus.presentacion.progreso.DiaDeLaSemana
import com.mevi.pupfocus.tema.ColoresDeLibros
import com.mevi.pupfocus.tema.Tema

private val Lomo = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)

/** Un libro por cada día de la semana; el más alto es el día con más tiempo. */
@Composable
fun RepisaDeLaSemana(semana: List<DiaDeLaSemana>, modifier: Modifier = Modifier) {
    val colores = ColoresDeLibros.semana
    Repisa(semana, alto = 115.dp, modifier) { i, dia ->
        Box(Modifier.fillMaxWidth().fillMaxHeight(dia.altura).background(colores[i], Lomo))
    }
}

/** La repisa del primer día, con el hueco de cada libro. */
@Composable
fun RepisaVacia(modifier: Modifier = Modifier) {
    val color = Tema.colores.tenue
    Repisa(HUECOS, alto = 84.dp, modifier.clearAndSetSemantics {}) { _, dia ->
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 1.dp).fillMaxHeight(dia.altura).orillaPunteada(color, esquina = 2.dp),
        )
    }
}

private val HUECOS = listOf("L" to 0.66f, "M" to 0.88f, "X" to 0.57f, "J" to 1f, "V" to 0.78f, "S" to 0.47f, "D" to 0.71f)
    .map { (letra, altura) -> DiaDeLaSemana(letra, altura, hablado = "") }

@Composable
private fun Repisa(
    dias: List<DiaDeLaSemana>,
    alto: Dp,
    modifier: Modifier,
    libro: @Composable (Int, DiaDeLaSemana) -> Unit,
) {
    Row(modifier.fillMaxWidth()) {
        dias.forEachIndexed { i, dia ->
            Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = dia.hablado }) {
                Box(Modifier.height(alto), contentAlignment = Alignment.BottomCenter) { libro(i, dia) }
                Box(Modifier.fillMaxWidth().height(9.dp).background(ColoresDeLibros.Repisa))
                BasicText(
                    text = dia.letra,
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                    style = TextStyle(
                        color = Tema.colores.texto,
                        fontFamily = Tema.letras.texto,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 14.sp, stepSize = 0.5.sp),
                )
            }
        }
    }
}
