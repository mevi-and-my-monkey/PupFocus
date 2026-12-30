package com.mevi.pupfocus.rincon

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.imagen
import com.mevi.pupfocus.componentes.orillaPunteada
import com.mevi.pupfocus.presentacion.rincon.Opcion
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Naranja
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

private const val POR_FILA = 3
private const val ESQUINA = 14
private val Quitado = Color(0xFFB8CCBC)
private val PorGanar = Color(0xFFA8C2A0)
private val Forma = RoundedCornerShape(ESQUINA.dp)

/** Los objetos de un lugar o la ropa. siluetas dice si se ve la forma de lo que falta por ganar. */
@Composable
fun Opciones(titulo: String, opciones: List<Opcion>, siluetas: Boolean, alTocar: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = titulo,
            modifier = Modifier.padding(start = 2.dp),
            color = Crema,
            fontFamily = Tema.letras.texto,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
        )
        opciones.chunked(POR_FILA).forEach { fila ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { opcion ->
                    val casilla = Modifier.weight(1f).fillMaxHeight().heightIn(min = 75.dp)
                    if (opcion.falta == null) {
                        Ganada(opcion, casilla) { alTocar(opcion.id) }
                    } else {
                        PorGanar(opcion, siluetas, casilla)
                    }
                }
                repeat(POR_FILA - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Ganada(opcion: Opcion, modifier: Modifier, alTocar: () -> Unit) {
    val orilla = if (opcion.puesto) Modifier.border(3.dp, Naranja, Forma) else Modifier
    Casilla(
        modifier
            .clip(Forma)
            .background(if (opcion.puesto) Crema else Quitado)
            .then(orilla)
            .toggleable(opcion.puesto, role = Role.Switch) { alTocar() },
    ) {
        Miniatura(opcion)
        Nombre(opcion.nombre, Tinta)
    }
}

@Composable
private fun PorGanar(opcion: Opcion, silueta: Boolean, modifier: Modifier) {
    Casilla(modifier.orillaPunteada(PorGanar, esquina = ESQUINA.dp).semantics(mergeDescendants = true) {}) {
        if (silueta) Miniatura(opcion, alto = 22, ColorFilter.tint(PorGanar))
        Nombre(opcion.nombre, Crema)
        Letrero(opcion.falta.orEmpty(), Crema, FontWeight.Medium)
    }
}

@Composable
private fun Casilla(modifier: Modifier, contenido: @Composable ColumnScope.() -> Unit) = Column(
    modifier = modifier.padding(horizontal = 6.dp, vertical = 5.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    content = contenido,
)

@Composable
private fun Miniatura(opcion: Opcion, alto: Int = 42, filtro: ColorFilter? = null) {
    // La imagen es cuadrada: la de un dibujo ancho sale de la casilla solo con su parte vacía.
    val lado = if (opcion.esAncha) alto * 1.4f else alto.toFloat()
    Box(Modifier.height(alto.dp), contentAlignment = Alignment.Center) {
        Image(imagen("mini", opcion.id), contentDescription = null, Modifier.requiredSize(lado.dp), colorFilter = filtro)
    }
}

@Composable
private fun Nombre(texto: String, color: Color) = Letrero(texto, color, FontWeight.ExtraBold)

/** Baja lo justo para no partir una palabra con letra muy grande. */
@Composable
private fun Letrero(texto: String, color: Color, peso: FontWeight) = BasicText(
    text = texto,
    modifier = Modifier.fillMaxWidth(),
    style = TextStyle(
        color = color,
        fontFamily = Tema.letras.texto,
        fontWeight = peso,
        textAlign = TextAlign.Center,
    ),
    maxLines = 1,
    autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 14.sp, stepSize = 0.5.sp),
)
