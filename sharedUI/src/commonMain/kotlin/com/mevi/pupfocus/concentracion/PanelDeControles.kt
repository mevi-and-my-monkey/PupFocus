package com.mevi.pupfocus.concentracion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.MenuInferior
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Durazno
import com.mevi.pupfocus.tema.Naranja
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_pausar
import pupfocus.sharedui.generated.resources.ic_reiniciar
import pupfocus.sharedui.generated.resources.ic_saltar

private val PuntoVerde = Color(0xFF9DBB92)
private val EnMenu = Color(0xFFC9DDD0)

@Composable
fun PanelDeControles(
    alReiniciar: () -> Unit,
    alPausar: () -> Unit,
    alSaltar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(Tema.colores.verde)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind { puntos() }
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BotonRedondo(Res.drawable.ic_reiniciar, "Reiniciar", 50.dp, 22.dp, Crema, alReiniciar)
            BotonRedondo(Res.drawable.ic_pausar, "Pausar", 72.dp, 30.dp, Durazno, alPausar)
            BotonRedondo(Res.drawable.ic_saltar, "Saltar", 50.dp, 22.dp, Crema, alSaltar)
        }
        MenuInferior(
            actual = Destino.INICIO,
            alElegir = alElegir,
            colorActual = Color.White,
            colorNormal = EnMenu,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
        )
    }
}

@Composable
private fun BotonRedondo(
    icono: DrawableResource,
    nombre: String,
    tamano: Dp,
    tamanoIcono: Dp,
    fondo: Color,
    alTocar: () -> Unit,
) {
    Surface(
        onClick = alTocar,
        modifier = Modifier.size(tamano).semantics {
            contentDescription = nombre
            role = Role.Button
        },
        shape = CircleShape,
        color = fondo,
        contentColor = Tinta,
    ) {
        Icon(painterResource(icono), contentDescription = null, Modifier.padding((tamano - tamanoIcono) / 2))
    }
}

/** La tela del sillón: puntos verdes y naranjas alternados cada 22 dp. */
private fun DrawScope.puntos() {
    val paso = 22.dp.toPx()
    val radio = 2.dp.toPx()
    var fila = 0
    while (fila * paso <= size.height) {
        val naranja = fila % 2 == 1
        var x = if (naranja) paso else 0f
        while (x <= size.width) {
            drawCircle(if (naranja) Naranja else PuntoVerde, radio, Offset(x, fila * paso))
            x += paso * 2
        }
        fila++
    }
}
