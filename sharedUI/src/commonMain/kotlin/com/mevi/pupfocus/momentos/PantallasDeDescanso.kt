package com.mevi.pupfocus.momentos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BarraClara
import com.mevi.pupfocus.componentes.BotonDeTexto
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.Temporizador
import com.mevi.pupfocus.presentacion.inicio.EstadoDescansoCorto
import com.mevi.pupfocus.presentacion.inicio.EstadoDescansoLargo
import com.mevi.pupfocus.presentacion.texto.Tiempo
import com.mevi.pupfocus.presentacion.texto.tiempoDe
import com.mevi.pupfocus.ramon.RamonDuerme
import com.mevi.pupfocus.ramon.RamonEnSuCama
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Naranja
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_huella

@Composable
fun PantallaDescansoCorto(estado: EstadoDescansoCorto, alSaltar: () -> Unit) = Descanso(
    titulo = "Descanso corto",
    tiempo = estado.tiempo,
    altoDeRamon = 206.dp,
    ramon = { RamonDuerme(it.requiredWidth(300.dp)) },
) {
    Column {
        Destacado(estado.sigue)
        Mensaje("Respira hondo. Ramón ya se durmió.")
    }
    BotonPrincipal("Saltar descanso", alSaltar)
}

@Composable
fun PantallaDescansoLargo(estado: EstadoDescansoLargo, alEmpezarOtro: () -> Unit, alTerminar: () -> Unit) = Descanso(
    titulo = "Descanso largo",
    tiempo = estado.tiempo,
    altoDeRamon = 144.dp,
    ramon = { RamonEnSuCama(it) },
    huellas = estado.sesiones,
) {
    Column {
        Destacado("¡Completaste el ciclo!")
        Mensaje("Al acabar el descanso no empieza nada solo. Tú decides si seguimos.")
    }
    Column {
        BotonPrincipal("Empezar otro ciclo", alEmpezarOtro)
        BotonDeTexto("Terminar por hoy", alTerminar)
    }
}

/** Todo verde, con Ramón dormido en medio. Con menos espacio, Ramón se encoge. */
@Composable
private fun Descanso(
    titulo: String,
    tiempo: Tiempo,
    altoDeRamon: Dp,
    ramon: @Composable (Modifier) -> Unit,
    huellas: Int = 0,
    final: @Composable ColumnScope.() -> Unit,
) {
    BarraClara()
    Column(Modifier.fillMaxSize().background(Tema.colores.verde).windowInsetsPadding(WindowInsets.safeDrawing)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(start = 26.dp, end = 26.dp, top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = titulo,
                modifier = Modifier.semantics { heading() },
                color = Crema,
                fontFamily = Tema.letras.texto,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
            )
            if (huellas > 0) Huellas(huellas)
        }
        Temporizador(tiempo, Crema, TextAlign.Start)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val escala = (maxHeight / altoDeRamon).coerceIn(0f, 1f)
            ramon(Modifier.offset(y = (-8).dp).scale(escala))
        }
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = final,
        )
    }
}

@Composable
private fun Huellas(cuantas: Int) {
    FlowRow(
        modifier = Modifier.clearAndSetSemantics { contentDescription = "$cuantas sesiones del ciclo" },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(cuantas) {
            Icon(painterResource(Res.drawable.ic_huella), contentDescription = null, Modifier.size(25.dp), tint = Naranja)
        }
    }
}

@Composable
private fun Destacado(texto: String) = Text(
    text = texto,
    color = Crema,
    fontFamily = Tema.letras.texto,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 20.sp,
)

@Composable
private fun Mensaje(texto: String) =
    Text(texto, color = Crema, fontFamily = Tema.letras.texto, fontSize = 17.sp, lineHeight = 23.sp)

@Preview
@Composable
private fun Corto() = PupFocusTema(deNoche = false) {
    PantallaDescansoCorto(EstadoDescansoCorto(tiempoDe(252_000), "Sigue la sesión 2 de 4"), {})
}

@Preview
@Composable
private fun Largo() = PupFocusTema(deNoche = true) {
    PantallaDescansoLargo(EstadoDescansoLargo(tiempoDe(872_000), 4), {}, {})
}
