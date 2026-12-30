package com.mevi.pupfocus.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Tema

/** Solo el título, mientras llega la fase de cada lugar. */
@Composable
fun PantallaPendiente(destino: Destino, alElegir: (Destino) -> Unit) {
    val colores = Tema.colores
    Column(Modifier.fillMaxSize().background(colores.pared).safeDrawingPadding()) {
        Text(
            text = destino.nombre,
            modifier = Modifier.weight(1f).padding(24.dp).semantics { heading() },
            color = colores.texto,
            fontFamily = Tema.letras.titulo,
            fontSize = 36.sp,
        )
        MenuInferior(destino, alElegir, colorActual = colores.texto, colorNormal = colores.tenue)
    }
}
