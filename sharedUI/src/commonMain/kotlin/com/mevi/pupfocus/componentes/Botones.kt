package com.mevi.pupfocus.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Durazno
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

private val Esquinas = RoundedCornerShape(16.dp)
private val Relleno = PaddingValues(12.dp)

/** El botón ancho color durazno del panel verde. En las hojas cambia de color. */
@Composable
fun BotonPrincipal(
    texto: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    fondo: Color = Durazno,
    letra: Color = Tinta,
) {
    Button(
        onClick = alTocar,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = Esquinas,
        colors = ButtonDefaults.buttonColors(containerColor = fondo, contentColor = letra),
        contentPadding = Relleno,
    ) { TextoDeBoton(texto) }
}

/** El mismo botón, solo con su orilla. */
@Composable
fun BotonDeOrilla(
    texto: String,
    alTocar: () -> Unit,
    color: Color = Tema.colores.texto,
    fondo: Color = Color.Transparent,
    activo: Boolean = true,
) {
    OutlinedButton(
        onClick = alTocar,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        enabled = activo,
        shape = Esquinas,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = fondo, contentColor = color),
        border = BorderStroke(2.dp, color),
        contentPadding = Relleno,
    ) { TextoDeBoton(texto) }
}

/** La opción secundaria: solo letras. */
@Composable
fun BotonDeTexto(texto: String, alTocar: () -> Unit, color: Color = Crema, activo: Boolean = true) {
    TextButton(
        onClick = alTocar,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        enabled = activo,
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) { TextoDeBoton(texto) }
}

@Composable
private fun TextoDeBoton(texto: String) = Text(
    text = texto,
    fontFamily = Tema.letras.texto,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 17.sp,
    textAlign = TextAlign.Center,
)
