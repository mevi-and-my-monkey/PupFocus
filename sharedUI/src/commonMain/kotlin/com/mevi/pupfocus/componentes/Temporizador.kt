package com.mevi.pupfocus.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.presentacion.texto.Tiempo
import com.mevi.pupfocus.tema.Tema

@Composable
fun Temporizador(tiempo: Tiempo, color: Color, alineado: TextAlign) {
    BasicText(
        text = tiempo.texto,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .semantics { contentDescription = tiempo.hablado },
        style = TextStyle(
            color = color,
            fontFamily = Tema.letras.titulo,
            textAlign = alineado,
            // Números del mismo ancho, para que el reloj no brinque al cambiar.
            fontFeatureSettings = "tnum",
        ),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 40.sp, maxFontSize = 88.sp),
    )
}
