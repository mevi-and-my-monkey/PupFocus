package com.mevi.pupfocus.inicio

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.ramon.RamonSaluda
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Dia
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.retrato_paliacate

@Composable
fun PantallaPermisoDeAvisos(alAceptar: () -> Unit, alRechazar: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Tema.colores.pared)) {
        Text(
            text = "¿Te aviso cuando acabe?",
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                )
                .padding(start = 26.dp, end = 26.dp, top = 16.dp)
                .semantics { heading() },
            color = Tema.colores.texto,
            fontFamily = Tema.letras.titulo,
            fontSize = 38.sp,
            lineHeight = 41.sp,
            // Renglones parejos, como en el diseño.
            style = TextStyle(lineBreak = LineBreak.Heading),
        )
        RamonEnSuCirculo(Modifier.weight(1f).fillMaxWidth())
        PanelInferior {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AvisoDeMuestra()
                Text(
                    text = "Así puedes salir de la app sin perder la cuenta. " +
                        "Solo te aviso al cambiar entre sesión y descanso.",
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = Crema,
                    fontFamily = Tema.letras.texto,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BotonPrincipal("Sí, avísame", alAceptar)
                    TextButton(alRechazar, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(
                            text = "Ahora no",
                            color = Crema,
                            fontFamily = Tema.letras.texto,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                        )
                    }
                }
            }
        }
    }
}

/** Alto que ocupa la escena en el diseño; con menos espacio se encoge. */
private const val ALTO_DE_LA_ESCENA = 246f

@Composable
private fun RamonEnSuCirculo(modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val escala = (maxHeight.value / ALTO_DE_LA_ESCENA).coerceIn(0f, 1f)
        Box(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(y = 23.dp * escala)
                .requiredSize(242.dp * escala)
                .background(Tema.colores.halo, CircleShape),
        )
        RamonSaluda(
            Modifier
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .offset(x = 13.dp * escala, y = 57.dp * escala)
                .width(202.dp * escala),
        )
    }
}

/** Así se ve el aviso. Es claro también de noche. */
@Composable
private fun AvisoDeMuestra() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Crema, RoundedCornerShape(20.dp))
            .padding(14.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.retrato_paliacate),
            contentDescription = null,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
            alignment = Alignment.TopCenter,
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "¡Lo lograste!",
                    modifier = Modifier.weight(1f).alignByBaseline(),
                    color = Tinta,
                    fontFamily = Tema.letras.texto,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                )
                Text(
                    text = "ahora",
                    modifier = Modifier.alignByBaseline(),
                    color = Dia.tenue,
                    fontFamily = Tema.letras.texto,
                    fontSize = 14.sp,
                )
            }
            Text(
                text = "Ramón ya se echó a descansar.",
                color = Tinta,
                fontFamily = Tema.letras.texto,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

@Preview
@Composable
private fun DeDia() = PupFocusTema(deNoche = false) { PantallaPermisoDeAvisos({}, {}) }

@Preview
@Composable
private fun DeNoche() = PupFocusTema(deNoche = true) { PantallaPermisoDeAvisos({}, {}) }
