package com.mevi.pupfocus.inicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.presentacion.inicio.EstadoAntesDeEmpezar
import com.mevi.pupfocus.presentacion.inicio.OpcionDeActividad
import com.mevi.pupfocus.presentacion.inicio.terminasA
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Durazno
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_mas
import pupfocus.sharedui.generated.resources.ic_menos

@Composable
fun PantallaAntesDeEmpezar(
    estado: EstadoAntesDeEmpezar,
    alElegirActividad: (Actividad) -> Unit,
    alRestar: () -> Unit,
    alSumar: () -> Unit,
    alEmpezar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Tema.colores.pared)) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                )
                .padding(start = 24.dp, end = 24.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "¿En qué te vas a concentrar?",
                modifier = Modifier.semantics { heading() },
                color = Tema.colores.texto,
                fontFamily = Tema.letras.titulo,
                fontSize = 32.sp,
                lineHeight = 35.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                estado.actividades.forEach { opcion ->
                    BotonDeActividad(opcion, Modifier.weight(1f)) { alElegirActividad(opcion.actividad) }
                }
            }
            Minutos(estado, alRestar, alSumar)
        }
        EscenaDeRamon(Encuadre.ANTES_DE_EMPEZAR, Modifier.weight(1f).fillMaxWidth())
        PanelInferior(Destino.INICIO, alElegir) { Arranque(estado, alEmpezar) }
    }
}

@Composable
private fun BotonDeActividad(opcion: OpcionDeActividad, modifier: Modifier, alTocar: () -> Unit) {
    val colores = Tema.colores
    Surface(
        selected = opcion.elegida,
        onClick = alTocar,
        modifier = modifier.semantics { role = Role.RadioButton },
        shape = RoundedCornerShape(14.dp),
        color = if (opcion.elegida) colores.inverso else Color.Transparent,
        border = BorderStroke(2.dp, colores.texto),
    ) {
        Box(Modifier.heightIn(min = 48.dp).padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
            BasicText(
                text = opcion.nombre,
                style = TextStyle(
                    color = if (opcion.elegida) colores.pared else colores.texto,
                    fontFamily = Tema.letras.texto,
                    fontWeight = FontWeight.ExtraBold,
                ),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 15.sp, stepSize = 0.5.sp),
            )
        }
    }
}

@Composable
private fun Minutos(estado: EstadoAntesDeEmpezar, alRestar: () -> Unit, alSumar: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BotonDeMinutos(Res.drawable.ic_menos, "Menos minutos", estado.puedeRestar, alRestar)
        BasicText(
            text = buildAnnotatedString {
                append("${estado.minutos}")
                withStyle(SpanStyle(fontSize = 0.5.em)) { append(" min") }
            },
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp).semantics {
                contentDescription = "${estado.minutos} minutos"
                liveRegion = LiveRegionMode.Polite
            },
            style = TextStyle(
                color = Tema.colores.texto,
                fontFamily = Tema.letras.titulo,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 56.sp, stepSize = 1.sp),
        )
        BotonDeMinutos(Res.drawable.ic_mas, "Más minutos", estado.puedeSumar, alSumar)
    }
}

@Composable
private fun BotonDeMinutos(icono: DrawableResource, nombre: String, activo: Boolean, alTocar: () -> Unit) {
    Surface(
        onClick = alTocar,
        modifier = Modifier.size(50.dp).alpha(if (activo) 1f else 0.38f).semantics {
            contentDescription = nombre
            role = Role.Button
        },
        enabled = activo,
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = Tema.colores.texto,
        border = BorderStroke(2.dp, Tema.colores.texto),
    ) {
        Icon(painterResource(icono), contentDescription = null, Modifier.padding(15.dp))
    }
}

@Composable
private fun Arranque(estado: EstadoAntesDeEmpezar, alEmpezar: () -> Unit) {
    val hora = horaLocal(estado.terminaEn)
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = alEmpezar,
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Durazno, contentColor = Tinta),
            contentPadding = PaddingValues(12.dp),
        ) {
            Text("Empezar", fontFamily = Tema.letras.texto, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
        Text(
            text = buildAnnotatedString {
                append("${estado.resumen}\n${terminasA(hora)}")
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(hora) }
            },
            color = Crema,
            fontFamily = Tema.letras.texto,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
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
    PantallaAntesDeEmpezar(
        estado = EstadoAntesDeEmpezar(
            actividades = listOf(
                OpcionDeActividad(Actividad.ESTUDIAR, "Estudiar", true),
                OpcionDeActividad(Actividad.TRABAJAR, "Trabajar", false),
                OpcionDeActividad(Actividad.LEER, "Leer", false),
            ),
            minutos = 25,
            puedeRestar = true,
            puedeSumar = true,
            resumen = "4 sesiones con descansos de 5 min.",
            terminaEn = 0,
        ),
        alElegirActividad = {},
        alRestar = {},
        alSumar = {},
        alEmpezar = {},
        alElegir = {},
    )
}
