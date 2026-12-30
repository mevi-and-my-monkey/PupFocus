package com.mevi.pupfocus.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

private val GrisDeAyuda = Color(0xFF757575)
private val Rojo = Color(0xFFB5402A)

/** Campo blanco de un renglón, de día y de noche. etiqueta es para los lectores de pantalla; tipo, para el autocompletado. */
@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    alEscribir: (String) -> Unit,
    modifier: Modifier = Modifier,
    ayuda: String = "",
    problema: String? = null,
    tipo: ContentType? = null,
    activo: Boolean = true,
    transformacion: VisualTransformation = VisualTransformation.None,
    teclado: KeyboardOptions = KeyboardOptions.Default,
    alTerminar: KeyboardActions = KeyboardActions.Default,
) {
    val letra = TextStyle(fontFamily = Tema.letras.texto, fontWeight = FontWeight.Medium, fontSize = 17.sp)
    val orilla = if (Tema.deNoche) Crema else Tinta
    OutlinedTextField(
        value = valor,
        onValueChange = alEscribir,
        modifier = modifier.fillMaxWidth().semantics {
            contentDescription = etiqueta
            tipo?.let { contentType = it }
            problema?.let { error(it) }
        },
        enabled = activo,
        textStyle = letra,
        placeholder = { Text(ayuda, style = letra) },
        isError = problema != null,
        visualTransformation = transformacion,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = teclado,
        keyboardActions = alTerminar,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Tinta,
            unfocusedTextColor = Tinta,
            disabledTextColor = Tinta,
            errorTextColor = Tinta,
            cursorColor = Tinta,
            errorCursorColor = Tinta,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = orilla,
            unfocusedBorderColor = orilla,
            disabledBorderColor = orilla,
            errorBorderColor = Rojo,
            focusedPlaceholderColor = GrisDeAyuda,
            unfocusedPlaceholderColor = GrisDeAyuda,
            disabledPlaceholderColor = GrisDeAyuda,
            errorPlaceholderColor = GrisDeAyuda,
        ),
    )
}
