package com.mevi.pupfocus.pasos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.Enlace
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.dominio.premios.Lugar
import com.mevi.pupfocus.presentacion.pasos.Paso
import com.mevi.pupfocus.presentacion.pasos.SesionDeMuestra
import com.mevi.pupfocus.presentacion.rincon.Habitacion
import com.mevi.pupfocus.ramon.EnCirculo
import com.mevi.pupfocus.ramon.RamonEnSuCirculo
import com.mevi.pupfocus.rincon.EscenaDelLugar
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.Naranja
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

private val DescansoCorto = Color(0xFFA9D2C1)
private val DescansoLargo = Color(0xFF6FA892)

@Composable
internal fun PasoDeRamon(alSeguir: () -> Unit, alSaltar: () -> Unit) = PantallaDePaso(
    encabezado = { Titulo("Él es\nRamón", tamano = 47.sp) },
    escena = { RamonEnSuCirculo(EnCirculo.PASO, it.fillMaxWidth(), crece = true) },
) {
    Puntos(Paso.RAMON)
    Explicacion("Va a estar contigo mientras te concentras. Si tú descansas, él también.")
    Botones(alSeguir, alSaltar)
}

@Composable
internal fun PasoDelTiempo(
    tramos: List<SesionDeMuestra>,
    explicacion: String,
    alSeguir: () -> Unit,
    alSaltar: () -> Unit,
) = PantallaDePaso(
    encabezado = { Titulo("Tú te concentras, él te cuida el tiempo", tamano = 32.sp) },
    escena = { modifier ->
        Box(modifier.fillMaxWidth().padding(start = 26.dp, end = 26.dp, bottom = 14.dp), Alignment.BottomCenter) {
            // Crece con la pantalla, pero no tanto que deje de parecer una lista.
            Column(Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                tramos.forEach { SesionYDescanso(it, Modifier.weight(1f)) }
            }
        }
    },
) {
    Puntos(Paso.TIEMPO)
    Explicacion(explicacion)
    Botones(alSeguir, alSaltar)
}

@Composable
private fun SesionYDescanso(tramo: SesionDeMuestra, modifier: Modifier) = Row(
    modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = tramo.hablado },
    horizontalArrangement = Arrangement.spacedBy(5.dp),
) {
    Bloque(tramo.foco, Naranja, peso = if (tramo.esLargo) 164f else 201f)
    Bloque(tramo.descanso, if (tramo.esLargo) DescansoLargo else DescansoCorto, peso = if (tramo.esLargo) 98f else 61f)
}

@Composable
private fun RowScope.Bloque(texto: String, color: Color, peso: Float) = Box(
    modifier = Modifier.weight(peso).fillMaxHeight().background(color, RoundedCornerShape(10.dp)).padding(4.dp),
    contentAlignment = Alignment.Center,
) {
    BasicText(
        text = texto,
        style = TextStyle(color = Tinta, fontFamily = Tema.letras.texto, fontWeight = FontWeight.ExtraBold),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 15.sp, stepSize = 0.5.sp),
    )
}

/** alTerminar recibe el nombre, que puede ir vacío. */
@Composable
internal fun PasoDeLaCasa(casa: Habitacion, alTerminar: (String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    PantallaDePaso(
        encabezado = { Titulo("Cada sesión llena su casa", tamano = 32.sp) },
        escena = { EscenaDelLugar(casa, it.fillMaxWidth()) },
    ) {
        Puntos(Paso.CASA)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = PREGUNTA,
                // El campo ya lo dice.
                modifier = Modifier.clearAndSetSemantics {},
                color = Crema,
                fontFamily = Tema.letras.texto,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
            )
            CampoDeNombre(nombre, alEscribir = { nombre = it }, alTerminar = { alTerminar(nombre) })
        }
        BotonPrincipal("Listo", alTocar = { alTerminar(nombre) })
    }
}

private const val PREGUNTA = "¿Cómo te llamas?"

@Composable
private fun CampoDeNombre(nombre: String, alEscribir: (String) -> Unit, alTerminar: () -> Unit) {
    val letra = TextStyle(fontFamily = Tema.letras.texto, fontWeight = FontWeight.Medium, fontSize = 17.sp)
    val orilla = if (Tema.deNoche) Crema else Tinta
    OutlinedTextField(
        value = nombre,
        onValueChange = alEscribir,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = PREGUNTA },
        textStyle = letra,
        placeholder = { Text("Tu nombre", style = letra) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { alTerminar() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Tinta,
            unfocusedTextColor = Tinta,
            cursorColor = Tinta,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = orilla,
            unfocusedBorderColor = orilla,
            focusedPlaceholderColor = GrisDeAyuda,
            unfocusedPlaceholderColor = GrisDeAyuda,
        ),
    )
}

private val GrisDeAyuda = Color(0xFF757575)

@Composable
private fun Botones(alSeguir: () -> Unit, alSaltar: () -> Unit) = Column(horizontalAlignment = Alignment.CenterHorizontally) {
    BotonPrincipal("Siguiente", alSeguir)
    Enlace("Saltar", alSaltar, color = Crema)
}

@Preview
@Composable
private fun Ramon() = PupFocusTema(deNoche = false) { PasoDeRamon({}, {}) }

@Preview
@Composable
private fun Casa() = PupFocusTema(deNoche = true) { PasoDeLaCasa(Habitacion(Lugar.SALA, listOf("tapete", "cojin"))) {} }
