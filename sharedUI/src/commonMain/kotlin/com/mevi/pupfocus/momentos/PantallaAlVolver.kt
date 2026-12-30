package com.mevi.pupfocus.momentos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.inicio.horaLocal
import com.mevi.pupfocus.presentacion.inicio.EstadoAlVolver
import com.mevi.pupfocus.presentacion.inicio.SesionPorConfirmar
import com.mevi.pupfocus.ramon.EnCirculo
import com.mevi.pupfocus.ramon.RamonEnSuCirculo
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_palomita

@Composable
fun PantallaAlVolver(estado: EstadoAlVolver, alMarcar: (String) -> Unit, alContar: () -> Unit) {
    val colores = Tema.colores
    Column(Modifier.fillMaxSize().background(colores.pared).windowInsetsPadding(WindowInsets.statusBars)) {
        RamonEnSuCirculo(EnCirculo.AL_VOLVER, Modifier.weight(1f).fillMaxWidth())
        PanelInferior(color = colores.hoja) {
            Column(
                Modifier
                    // Con muchas sesiones o letra grande se desliza; el botón siempre queda a la vista.
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp),
            ) {
                Text(
                    text = "¡Volviste!\n¿Estuviste concentrado?",
                    modifier = Modifier.semantics { heading() },
                    color = colores.texto,
                    fontFamily = Tema.letras.titulo,
                    fontSize = 31.sp,
                    lineHeight = 34.sp,
                )
                Texto(estado.explicacion, Modifier.padding(top = 10.dp, bottom = 14.dp))
                HorizontalDivider(color = colores.raya)
                estado.sesiones.forEach { sesion ->
                    Sesion(sesion) { alMarcar(sesion.id) }
                    HorizontalDivider(color = colores.raya)
                }
            }
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BotonPrincipal(estado.boton, alContar, fondo = colores.accion, letra = Color.White)
                Texto("Tu racha sigue igual.", Modifier.fillMaxWidth(), alineado = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Sesion(sesion: SesionPorConfirmar, alTocar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(sesion.marcada, role = Role.Checkbox) { alTocar() }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Casilla(sesion.marcada)
        Column(Modifier.weight(1f)) {
            Texto(sesion.actividad, peso = FontWeight.ExtraBold)
            Texto("${horaLocal(sesion.inicio)} a ${horaLocal(sesion.fin)}")
        }
        Texto(sesion.duracion, peso = FontWeight.ExtraBold)
    }
}

@Composable
private fun Casilla(marcada: Boolean) {
    val forma = RoundedCornerShape(9.dp)
    val dibujo = if (marcada) {
        Modifier.background(Tema.colores.accion, forma)
    } else {
        Modifier.border(2.dp, Tema.colores.texto, forma)
    }
    Box(Modifier.size(28.dp).then(dibujo), contentAlignment = Alignment.Center) {
        if (marcada) {
            Icon(painterResource(Res.drawable.ic_palomita), contentDescription = null, Modifier.size(18.dp), Color.White)
        }
    }
}

@Composable
private fun Texto(
    texto: String,
    modifier: Modifier = Modifier,
    peso: FontWeight = FontWeight.Normal,
    alineado: TextAlign = TextAlign.Start,
) = Text(
    text = texto,
    modifier = modifier,
    color = Tema.colores.texto,
    fontFamily = Tema.letras.texto,
    fontWeight = peso,
    fontSize = 16.sp,
    lineHeight = 21.sp,
    textAlign = alineado,
)

@Preview
@Composable
private fun DeDia() = PupFocusTema(deNoche = false) {
    PantallaAlVolver(
        EstadoAlVolver(
            explicacion = "Pasaron dos sesiones. Marca las que sí hiciste.",
            sesiones = listOf(true, false).mapIndexed { i, marcada ->
                SesionPorConfirmar("$i", "Estudiar", 0, 1_500_000, "25 min", marcada)
            },
            boton = "Contar una",
        ),
        alMarcar = {},
        alContar = {},
    )
}
