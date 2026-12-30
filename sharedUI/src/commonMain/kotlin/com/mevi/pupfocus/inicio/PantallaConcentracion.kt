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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mevi.pupfocus.componentes.Letras
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.componentes.Temporizador
import com.mevi.pupfocus.dominio.escena.Fondo
import com.mevi.pupfocus.momentos.HojaTerminarAntes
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
    alPausarUnRato: () -> Unit,
    alTerminar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    var terminando by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Tema.colores.pared)) {
        // Las fugaces traen sus propias estrellas.
        if (Tema.deNoche && estado.escena.deNoche != Fondo.ESTRELLAS_FUGACES) Estrellas(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Column(
                // Por encima de Ramón: si no, TalkBack da por tapados los textos que caen en su imagen.
                Modifier.zIndex(1f).windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
            ) {
                Encabezado(estado)
                Temporizador(estado.tiempo, Tema.colores.texto, TextAlign.Center)
                EnQueVa(estado)
            }
            EscenaDeLaSesion(estado.escena, estado.enPausa, Modifier.weight(1f).fillMaxWidth())
            PanelInferior(Destino.INICIO, alElegir) {
                ControlesDelCiclo(estado.enPausa, alReiniciar, alPausarOContinuar, alSaltar = { terminando = true })
            }
        }
    }
    if (terminando) {
        HojaTerminarAntes(
            explicacion = estado.alTerminarAntes,
            alSeguir = { terminando = false },
            alPausar = {
                terminando = false
                alPausarUnRato()
            },
            alTerminar = alTerminar,
        )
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

/** En qué sesión va. En pausa se vuelve una etiqueta llena, para que se note. */
@Composable
private fun EnQueVa(estado: EstadoConcentracion) = Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
) {
    Letras(
        texto = estado.sesion,
        modifier = Modifier
            .semantics { liveRegion = LiveRegionMode.Polite }
            .background(if (estado.enPausa) Tema.colores.texto else Color.Transparent, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        peso = FontWeight.Bold,
        color = if (estado.enPausa) Tema.colores.pared else Tema.colores.texto,
        alineacion = TextAlign.Center,
    )
    estado.sigueEn?.let { falta ->
        Letras(
            texto = falta.texto,
            modifier = Modifier.semantics { contentDescription = falta.hablado },
            peso = FontWeight.Medium,
            alineacion = TextAlign.Center,
        )
    }
}

@Preview
@Composable
private fun DeDia() = Muestra(deNoche = false)

@Preview
@Composable
private fun DeNoche() = Muestra(deNoche = true)

@Composable
private fun Muestra(deNoche: Boolean) = PupFocusTema(deNoche) {
    PantallaConcentracion(estadoConcentracion("Sam", 5, 1_067_000, "Sesión 2 de 4"), {}, {}, {}, {}, {})
}
