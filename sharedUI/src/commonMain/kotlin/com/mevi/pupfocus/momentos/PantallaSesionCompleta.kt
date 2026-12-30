package com.mevi.pupfocus.momentos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonDeTexto
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.componentes.imagen
import com.mevi.pupfocus.presentacion.inicio.EstadoSesionCompleta
import com.mevi.pupfocus.presentacion.inicio.Premio
import com.mevi.pupfocus.presentacion.texto.tiempoDe
import com.mevi.pupfocus.ramon.EnCirculo
import com.mevi.pupfocus.ramon.RamonEnSuCirculo
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema

@Composable
fun PantallaSesionCompleta(estado: EstadoSesionCompleta, alSeguir: () -> Unit, alDescansar: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Tema.colores.pared)) {
        Text(
            text = "¡Sesión\ncompleta!",
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                )
                .padding(start = 26.dp, end = 26.dp, top = 16.dp)
                .semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
            color = Tema.colores.texto,
            fontFamily = Tema.letras.titulo,
            fontSize = 47.sp,
            lineHeight = 49.sp,
        )
        EnQueVa(estado)
        RamonEnSuCirculo(EnCirculo.CELEBRA, Modifier.weight(1f).fillMaxWidth())
        PanelInferior(redondo = false) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                estado.premio?.let { PremioNuevo(it) }
                BotonPrincipal("Seguir concentrado", alSeguir)
                BotonDeTexto("Tomar un descanso", alDescansar)
            }
        }
    }
}

/** Cuántas sesiones lleva y que el descanso ya está corriendo. */
@Composable
private fun EnQueVa(estado: EstadoSesionCompleta) {
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(start = 26.dp, end = 26.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Text(estado.avance, color = Tema.colores.texto, fontFamily = Tema.letras.texto, fontSize = 17.sp)
        Text(
            text = estado.descanso.texto,
            modifier = Modifier.semantics { contentDescription = estado.descanso.hablado },
            color = Tema.colores.texto,
            fontFamily = Tema.letras.texto,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
        )
    }
}

@Composable
private fun PremioNuevo(premio: Premio) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Sobre crema se distinguen todos los objetos, como en su rincón.
        Box(Modifier.background(Crema, RoundedCornerShape(14.dp)).padding(6.dp)) {
            Image(
                painter = imagen("mini", premio.id),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
        }
        Column {
            Text("Nuevo para su rincón", color = Crema, fontFamily = Tema.letras.texto, fontSize = 15.sp)
            Text(
                text = premio.nombre,
                color = Crema,
                fontFamily = Tema.letras.texto,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
            )
        }
    }
}

@Preview
@Composable
private fun DeDia() = PupFocusTema(deNoche = false) {
    PantallaSesionCompleta(EstadoSesionCompleta("Terminaste la sesión 2 de 4", tiempoDe(300_000), Premio("lampara", "Lámpara cálida")), {}, {})
}

@Preview
@Composable
private fun DeNocheSinPremio() = PupFocusTema(deNoche = true) {
    PantallaSesionCompleta(EstadoSesionCompleta("Terminaste las 4 sesiones", tiempoDe(900_000), null), {}, {})
}
