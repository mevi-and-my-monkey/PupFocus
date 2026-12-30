package com.mevi.pupfocus.rincon

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonDeIcono
import com.mevi.pupfocus.componentes.Enlace
import com.mevi.pupfocus.tema.Tema
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_adelante
import pupfocus.sharedui.generated.resources.ic_atras

/** Los lados miden lo mismo para que el título quede al centro. */
private val Lado = 92.dp

@Composable
fun EncabezadoDelRincon(
    titulo: String,
    detalle: String,
    izquierda: @Composable () -> Unit,
    derecha: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(Lado)) { izquierda() }
        Column(
            // Al cambiar de lugar, los lectores de pantalla dicen cuál es.
            Modifier.weight(1f).clearAndSetSemantics {
                contentDescription = "$titulo, $detalle"
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        ) {
            Linea(titulo, Tema.letras.titulo, tamano = 31)
            Linea(detalle, Tema.letras.texto, tamano = 15)
        }
        Box(Modifier.width(Lado), contentAlignment = Alignment.CenterEnd) { derecha() }
    }
}

@Composable
private fun Linea(texto: String, letra: FontFamily, tamano: Int) = BasicText(
    text = texto,
    modifier = Modifier.fillMaxWidth(),
    style = TextStyle(
        color = Tema.colores.texto,
        fontFamily = letra,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    ),
    maxLines = 1,
    autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = tamano.sp, stepSize = 0.5.sp),
)

@Composable
fun FlechaAtras(nombre: String, alTocar: () -> Unit) = BotonDeIcono(Res.drawable.ic_atras, nombre, alTocar)

@Composable
fun FlechaAdelante(nombre: String, alTocar: () -> Unit) = BotonDeIcono(Res.drawable.ic_adelante, nombre, alTocar)

@Composable
fun Vestirlo(alTocar: () -> Unit) = Enlace("Vestirlo", alTocar)
