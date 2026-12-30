package com.mevi.pupfocus.pasos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.presentacion.pasos.Paso
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Durazno
import com.mevi.pupfocus.tema.Tema

private val PuntoApagado = Color(0xFF6FA892)

/** Título, ilustración y panel verde. Con letra muy grande el panel se desliza, para no tapar todo lo demás. */
@Composable
internal fun PantallaDePaso(
    encabezado: @Composable () -> Unit,
    escena: @Composable (Modifier) -> Unit,
    panel: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Tema.colores.pared)) {
        val maximoDelPanel = maxHeight * 0.6f
        Column {
            Box(
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(start = 26.dp, end = 26.dp, top = 16.dp, bottom = 12.dp),
            ) { encabezado() }
            escena(Modifier.weight(1f))
            PanelInferior {
                Column(
                    modifier = Modifier
                        .heightIn(max = maximoDelPanel)
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = panel,
                )
            }
        }
    }
}

/** Los tres puntos: el del paso actual es más largo. */
@Composable
internal fun ColumnScope.Puntos(actual: Paso) = Row(
    modifier = Modifier.align(Alignment.CenterHorizontally).clearAndSetSemantics {
        contentDescription = "Paso ${actual.ordinal} de ${Paso.entries.lastIndex}"
    },
    horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    (Paso.entries - Paso.BIENVENIDA).forEach { paso ->
        val esActual = paso == actual
        Box(Modifier.size(if (esActual) 26.dp else 9.dp, 9.dp).background(if (esActual) Durazno else PuntoApagado, CircleShape))
    }
}

@Composable
internal fun Explicacion(texto: String) = Text(
    text = texto,
    modifier = Modifier.fillMaxWidth(),
    color = Crema,
    fontFamily = Tema.letras.texto,
    fontSize = 18.sp,
    lineHeight = 25.sp,
    textAlign = TextAlign.Center,
)
