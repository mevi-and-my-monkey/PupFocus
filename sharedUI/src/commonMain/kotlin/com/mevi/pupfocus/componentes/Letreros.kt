package com.mevi.pupfocus.componentes

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Título de pantalla. */
@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier, tamano: TextUnit = 36.sp) = Text(
    text = texto,
    modifier = modifier.semantics { heading() },
    color = Tema.colores.texto,
    fontFamily = Tema.letras.titulo,
    fontSize = tamano,
    lineHeight = tamano * 1.1f,
)

/** Un texto normal, con la letra de la app. */
@Composable
fun Letras(
    texto: String,
    modifier: Modifier = Modifier,
    peso: FontWeight = FontWeight.Normal,
    color: Color = Tema.colores.texto,
    tamano: Int = 16,
    alineacion: TextAlign = TextAlign.Start,
) = Text(
    text = texto,
    modifier = modifier,
    color = color,
    fontFamily = Tema.letras.texto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = (tamano * 1.4f).sp,
    textAlign = alineacion,
)

/** Letras subrayadas que llevan a otra pantalla. */
@Composable
fun Enlace(
    texto: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Tema.colores.texto,
    tamano: TextUnit = 17.sp,
    activo: Boolean = true,
) {
    TextButton(onClick = alTocar, modifier = modifier.defaultMinSize(minHeight = 48.dp), enabled = activo) {
        BasicText(
            text = texto,
            style = TextStyle(
                color = color,
                fontFamily = Tema.letras.texto,
                fontWeight = FontWeight.ExtraBold,
                textDecoration = TextDecoration.Underline,
            ),
            maxLines = 1,
            // Con letra muy grande baja lo justo para no partir la palabra.
            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = tamano, stepSize = 0.5.sp),
        )
    }
}

@Composable
fun BotonDeIcono(icono: DrawableResource, nombre: String, alTocar: () -> Unit, color: Color = Tema.colores.texto) {
    IconButton(onClick = alTocar) {
        Icon(painterResource(icono), contentDescription = nombre, tint = color)
    }
}
