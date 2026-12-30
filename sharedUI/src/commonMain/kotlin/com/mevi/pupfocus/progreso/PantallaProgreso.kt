package com.mevi.pupfocus.progreso

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.Enlace
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.componentes.imagen
import com.mevi.pupfocus.componentes.orillaPunteada
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.MenuInferior
import com.mevi.pupfocus.presentacion.progreso.DiaDeLaSemana
import com.mevi.pupfocus.presentacion.progreso.LugarDeRetrato
import com.mevi.pupfocus.presentacion.progreso.ProgresoConSesiones
import com.mevi.pupfocus.presentacion.progreso.RetratoGanado
import com.mevi.pupfocus.presentacion.progreso.RetratoPendiente
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema

private const val POR_FILA = 3
private const val PROPORCION_RETRATO = 0.7f

@Composable
fun PantallaProgreso(estado: ProgresoConSesiones, alVerHistorial: () -> Unit, alElegir: (Destino) -> Unit) {
    val colores = Tema.colores
    val negritas = SpanStyle(fontWeight = FontWeight.ExtraBold)
    Column(Modifier.fillMaxSize().background(colores.pared).safeDrawingPadding()) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        ) {
            Titulo("Tu progreso", Modifier.padding(top = 18.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(negritas) { append(estado.racha) }
                    append(" de racha y ")
                    withStyle(negritas) { append(estado.tiempo) }
                    append(" esta semana")
                },
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                color = colores.texto,
                fontFamily = Tema.letras.texto,
                fontSize = 16.sp,
            )
            RepisaDeLaSemana(estado.semana)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp).semantics(mergeDescendants = true) { heading() },
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Subtitulo("Sus retratos")
                Subtitulo(estado.cuantos)
            }
            Retratos(estado.retratos, estado.faltan)
            Enlace("Ver historial", alVerHistorial, Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp))
        }
        MenuInferior(Destino.PROGRESO, alElegir, colorActual = colores.texto, colorNormal = colores.tenue)
    }
}

/** Primero los ganados y después sus huecos. */
@Composable
private fun Retratos(ganados: List<RetratoGanado>, faltan: List<RetratoPendiente>) {
    val lugares: List<LugarDeRetrato> = ganados + faltan
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        lugares.chunked(POR_FILA).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                fila.forEach { retrato ->
                    val marco = Modifier.weight(1f).aspectRatio(PROPORCION_RETRATO)
                    when (retrato) {
                        is RetratoGanado -> Image(
                            painter = imagen("retrato", retrato.id),
                            contentDescription = retrato.descripcion,
                            modifier = marco.background(retrato.marco()).padding(7.dp),
                            contentScale = ContentScale.Crop,
                        )
                        is RetratoPendiente -> Hueco(retrato, marco)
                    }
                }
            }
        }
    }
}

private fun RetratoGanado.marco(): Color = when (id) {
    "gorro" -> Color(0xFF894B2A)
    "corbata" -> Color(0xFF2B1D18)
    "risa" -> Color(0xFFC96A2B)
    "paliacate" -> Color(0xFF2F7566)
    "dormido" -> Color(0xFF792A39)
    // El diseño no muestra el de los lentes.
    else -> Color(0xFF2B4A78)
}

@Composable
private fun Hueco(retrato: RetratoPendiente, modifier: Modifier) {
    Box(modifier.orillaPunteada(Tema.colores.tenue, grosor = 3.dp).padding(8.dp), contentAlignment = Alignment.Center) {
        BasicText(
            text = "${retrato.meta}\n${retrato.cuanto}",
            modifier = Modifier.clearAndSetSemantics { contentDescription = retrato.hablado },
            style = TextStyle(
                color = Tema.colores.texto,
                fontFamily = Tema.letras.texto,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            ),
            // Sin partir palabras: si la letra es muy grande, se encoge.
            softWrap = false,
            maxLines = 2,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 15.sp, stepSize = 0.5.sp),
        )
    }
}

@Composable
private fun Subtitulo(texto: String) = Text(
    text = texto,
    color = Tema.colores.texto,
    fontFamily = Tema.letras.texto,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 17.sp,
)

@Preview
@Composable
private fun DeDia() = Muestra(deNoche = false)

@Preview
@Composable
private fun DeNoche() = Muestra(deNoche = true)

@Composable
private fun Muestra(deNoche: Boolean) = PupFocusTema(deNoche) {
    PantallaProgreso(
        ProgresoConSesiones(
            racha = "6 días",
            tiempo = "7h 55m",
            semana = "LMXJVSD".toList().zip(listOf(0.6f, 0.8f, 0.4f, 1f, 0.8f, 0.2f, 0f)) { letra, alto -> DiaDeLaSemana("$letra", alto, "") },
            retratos = listOf("gorro", "corbata", "risa", "paliacate", "dormido").map { RetratoGanado(it, "") },
            faltan = listOf(RetratoPendiente("Racha de", "10 días")),
            cuantos = "5 / 6",
        ),
        {}, {},
    )
}
