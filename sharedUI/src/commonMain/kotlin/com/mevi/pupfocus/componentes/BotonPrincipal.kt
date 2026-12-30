package com.mevi.pupfocus.componentes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Durazno
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

/** El botón ancho color durazno del panel verde. */
@Composable
fun BotonPrincipal(texto: String, alTocar: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = alTocar,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Durazno, contentColor = Tinta),
        contentPadding = PaddingValues(12.dp),
    ) {
        Text(texto, fontFamily = Tema.letras.texto, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
    }
}
