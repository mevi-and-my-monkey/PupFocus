package com.mevi.pupfocus.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.MenuInferior
import com.mevi.pupfocus.tema.Tema

private val EnMenu = Color(0xFFC9DDD0)

/** Panel verde de abajo, con el menú al final. */
@Composable
fun PanelInferior(actual: Destino, alElegir: (Destino) -> Unit, contenido: @Composable () -> Unit) = PanelInferior {
    contenido()
    MenuInferior(
        actual = actual,
        alElegir = alElegir,
        colorActual = Color.White,
        colorNormal = EnMenu,
        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
    )
}

/** El mismo panel, para las pantallas que no llevan menú. */
@Composable
fun PanelInferior(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(Tema.colores.verde)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            ),
        content = contenido,
    )
}
