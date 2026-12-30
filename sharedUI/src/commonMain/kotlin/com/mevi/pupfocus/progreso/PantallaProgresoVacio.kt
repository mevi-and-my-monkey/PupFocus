package com.mevi.pupfocus.progreso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.ramon.RamonSaluda
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Tema

/** El primer día, sin ninguna sesión. */
@Composable
fun PantallaProgresoVacio(alEmpezar: () -> Unit, alElegir: (Destino) -> Unit) {
    Column(Modifier.fillMaxSize().background(Tema.colores.pared).windowInsetsPadding(WindowInsets.statusBars)) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            Titulo("Tu progreso", Modifier.padding(top = 18.dp))
            Texto("Aquí todavía no hay nada, y está bien.", Tema.colores.texto, Modifier.padding(top = 6.dp, bottom = 20.dp))
            RepisaVacia()
        }
        // Lo que asoma Ramón en el diseño, en dp: con menos espacio se encoge.
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            val escala = (maxHeight.value / 212f).coerceIn(0f, 1f)
            RamonSaluda(
                Modifier
                    .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                    .offset(y = 76.dp * escala)
                    .width(172.dp * escala),
            )
        }
        PanelInferior(Destino.PROGRESO, alElegir) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Texto(
                    "Tu primera sesión pone el primer libro en la repisa y el tapete en la sala.",
                    Crema, Modifier.fillMaxWidth(), TextAlign.Center,
                )
                BotonPrincipal("Empezar la primera", alEmpezar)
            }
        }
    }
}

@Composable
private fun Texto(texto: String, color: Color, modifier: Modifier, alineado: TextAlign = TextAlign.Start) = Text(
    text = texto,
    modifier = modifier,
    color = color,
    fontFamily = Tema.letras.texto,
    fontSize = 16.sp,
    lineHeight = 23.sp,
    textAlign = alineado,
)
