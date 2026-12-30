package com.mevi.pupfocus.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.presentacion.inicio.EstadoConcentracion
import com.mevi.pupfocus.presentacion.inicio.estadoConcentracion
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema

@Composable
fun PantallaConcentracion(
    estado: EstadoConcentracion,
    alReiniciar: () -> Unit,
    alPausarOContinuar: () -> Unit,
    alSaltar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Tema.colores.pared)) {
        if (Tema.deNoche) Estrellas(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
            ) {
                Encabezado(estado)
                Temporizador(estado)
            }
            EscenaDeRamon(Encuadre.CONCENTRACION, Modifier.weight(1f).fillMaxWidth())
            PanelInferior(Destino.INICIO, alElegir) {
                ControlesDelCiclo(estado.enPausa, alReiniciar, alPausarOContinuar, alSaltar)
            }
        }
    }
}

@Composable
private fun Encabezado(estado: EstadoConcentracion) {
    val estilo = TextStyle(
        color = Tema.colores.texto,
        fontFamily = Tema.letras.texto,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 26.dp, end = 26.dp, top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(estado.saludo, Modifier.weight(1f), style = estilo)
        Text(estado.racha, style = estilo)
    }
}

@Composable
private fun Temporizador(estado: EstadoConcentracion) {
    BasicText(
        text = estado.tiempo,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .semantics { contentDescription = estado.tiempoHablado },
        style = TextStyle(
            color = Tema.colores.texto,
            fontFamily = Tema.letras.titulo,
            textAlign = TextAlign.Center,
            // Números del mismo ancho, para que el reloj no brinque al cambiar.
            fontFeatureSettings = "tnum",
        ),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 40.sp, maxFontSize = 88.sp),
    )
}

@Preview
@Composable
private fun DeDia() = Muestra(deNoche = false)

@Preview
@Composable
private fun DeNoche() = Muestra(deNoche = true)

@Composable
private fun Muestra(deNoche: Boolean) = PupFocusTema(deNoche) {
    PantallaConcentracion(estadoConcentracion("Sam", 5, Fase.FOCO, 1_067_000), {}, {}, {}, {})
}
