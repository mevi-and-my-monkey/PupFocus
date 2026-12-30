package com.mevi.pupfocus.rincon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.PanelInferior
import com.mevi.pupfocus.dominio.premios.Lugar
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.presentacion.rincon.EstadoRincon
import com.mevi.pupfocus.presentacion.rincon.Habitacion
import com.mevi.pupfocus.presentacion.rincon.LugarAbierto
import com.mevi.pupfocus.presentacion.rincon.LugarCerrado
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Durazno
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_candado

@Composable
fun PantallaRincon(
    estado: EstadoRincon,
    alTocar: (String) -> Unit,
    alIrAlAnterior: () -> Unit,
    alIrAlSiguiente: () -> Unit,
    alVestir: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    EscenaYPanel(
        actual = Destino.RINCON,
        alElegir = alElegir,
        fondo = estado.habitacion.lugar.pared(),
        encabezado = {
            EncabezadoDelRincon(
                titulo = estado.nombre,
                detalle = estado.detalle,
                izquierda = {
                    if (estado.seViste) Vestirlo(alVestir)
                    if (estado.hayAnterior) FlechaAtras("Lugar anterior", alIrAlAnterior)
                },
                derecha = { if (estado.haySiguiente) FlechaAdelante("Lugar siguiente", alIrAlSiguiente) },
            )
        },
        escena = { EscenaDelLugar(estado.habitacion, it) },
    ) {
        when (val panel = estado.panel) {
            is LugarAbierto -> Opciones("Toca un objeto para ponerlo o quitarlo", panel.objetos, siluetas = false, alTocar)
            is LugarCerrado -> Cerrado(panel, alIrAlAnterior)
        }
    }
}

/** fondo sigue detrás del encabezado y en las esquinas del panel. Con letra muy grande el panel se desliza, para que Ramón siempre se vea. */
@Composable
internal fun EscenaYPanel(
    actual: Destino,
    alElegir: (Destino) -> Unit,
    fondo: Color,
    encabezado: @Composable () -> Unit,
    escena: @Composable (Modifier) -> Unit,
    panel: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(fondo)) {
        val altoDelPanel = maxHeight * 0.42f
        Column(Modifier.fillMaxSize()) {
            encabezado()
            escena(Modifier.weight(1f).fillMaxWidth())
            PanelInferior(actual, alElegir) {
                Box(Modifier.heightIn(max = altoDelPanel).verticalScroll(rememberScrollState())) { panel() }
            }
        }
    }
}

@Composable
private fun Cerrado(panel: LugarCerrado, alIrAlAnterior: () -> Unit) {
    Column(
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(painterResource(Res.drawable.ic_candado), contentDescription = null, Modifier.size(44.dp), Durazno)
            Texto("Todavía está cerrado", FontWeight.ExtraBold, tamano = 19)
        }
        Texto(panel.explicacion)
        BotonPrincipal(panel.boton, alIrAlAnterior)
    }
}

@Composable
private fun Texto(texto: String, peso: FontWeight = FontWeight.Medium, tamano: Int = 16) = Text(
    text = texto,
    color = Crema,
    fontFamily = Tema.letras.texto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = (tamano * 1.35f).sp,
)

@Preview
@Composable
private fun Cerrada() = PupFocusTema(deNoche = false) {
    PantallaRincon(
        EstadoRincon(
            habitacion = Habitacion(
                Lugar.RECAMARA, detras = listOf("luna", "canasta", "camagris", "pato", "gato"), cerrada = true,
            ), nombre = "Recámara", detalle = "Cerrada", hayAnterior = true, haySiguiente = true,
            panel = LugarCerrado("Completa la sala para abrirla. Te falta 1 objeto: el librero, en 2 sesiones.", "Ver la sala"),
        ),
        {}, {}, {}, {}, {},
    )
}
