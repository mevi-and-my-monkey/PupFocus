package com.mevi.pupfocus.navegacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.painterResource

/** Sin fondo propio: cada pantalla lo pone sobre su panel y elige los colores. */
@Composable
fun MenuInferior(
    actual: Destino,
    alElegir: (Destino) -> Unit,
    colorActual: Color,
    colorNormal: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 12.dp).selectableGroup()) {
        Destino.entries.forEach { destino ->
            val elegido = destino == actual
            val color = if (elegido) colorActual else colorNormal
            Column(
                modifier = Modifier
                    .weight(1f)
                    .selectable(selected = elegido, role = Role.Tab, onClick = { alElegir(destino) })
                    .heightIn(min = 56.dp)
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            ) {
                Icon(painterResource(destino.icono), contentDescription = null, Modifier.size(22.dp), tint = color)
                BasicText(
                    text = destino.nombre,
                    style = TextStyle(
                        color = color,
                        fontFamily = Tema.letras.texto,
                        fontWeight = if (elegido) FontWeight.ExtraBold else FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    // Con letra muy grande baja lo justo para no cortar el nombre.
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 12.sp, stepSize = 0.5.sp),
                )
            }
        }
    }
}
