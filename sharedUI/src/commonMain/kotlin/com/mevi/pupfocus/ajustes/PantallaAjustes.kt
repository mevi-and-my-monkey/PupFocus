package com.mevi.pupfocus.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.dominio.ajustes.Medida
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.MenuInferior
import com.mevi.pupfocus.presentacion.ajustes.EstadoAjustes
import com.mevi.pupfocus.presentacion.ajustes.MedidaAjustable
import com.mevi.pupfocus.presentacion.cuenta.ConCuenta
import com.mevi.pupfocus.presentacion.cuenta.EstadoCuenta
import com.mevi.pupfocus.presentacion.cuenta.SinCuenta
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_mas
import pupfocus.sharedui.generated.resources.ic_menos

@Composable
fun PantallaAjustes(
    estado: EstadoAjustes,
    cuenta: EstadoCuenta,
    alVerCuenta: () -> Unit,
    alRestar: (Medida) -> Unit,
    alSumar: (Medida) -> Unit,
    alEmpezarSolo: (Boolean) -> Unit,
    alLadrar: (Boolean) -> Unit,
    alAvisar: (Boolean) -> Unit,
    alPonerModoNoche: (Boolean) -> Unit,
    alElegir: (Destino) -> Unit,
) {
    val colores = Tema.colores
    Column(Modifier.fillMaxSize().background(colores.pared).safeDrawingPadding()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 8.dp),
        ) {
            Titulo("Ajustes")
            TarjetaDeCuenta(cuenta, alVerCuenta, Modifier.padding(top = 14.dp, bottom = 10.dp))
            estado.medidas.forEach { Contador(it, { alRestar(it.medida) }, { alSumar(it.medida) }) }
            Interruptor("Empezar automáticamente", estado.empiezaSolo, alEmpezarSolo)
            Interruptor("Ladridos suaves", estado.ladridos, alLadrar)
            Interruptor("Notificaciones", estado.avisos, alAvisar)
            Interruptor("Modo noche", estado.modoNoche, alPonerModoNoche)
        }
        MenuInferior(Destino.AJUSTES, alElegir, colorActual = colores.texto, colorNormal = colores.tenue)
    }
}

@Composable
private fun TarjetaDeCuenta(cuenta: EstadoCuenta, alTocar: () -> Unit, modifier: Modifier) = Column(
    modifier.fillMaxWidth().background(Tema.colores.verde, RoundedCornerShape(20.dp)).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    val (titulo, texto, boton) = when (cuenta) {
        is SinCuenta -> Triple("Estás sin cuenta", cuenta.texto, "Iniciar sesión o crear cuenta")
        is ConCuenta -> Triple(cuenta.nombre, cuenta.correo, "Tu cuenta")
    }
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Texto(titulo, peso = FontWeight.ExtraBold, color = Crema, tamano = 18)
        if (texto.isNotEmpty()) Texto(texto, peso = FontWeight.Normal, color = Crema, tamano = 15)
    }
    BotonPrincipal(boton, alTocar)
}

/** Con letra muy grande, los botones pasan al siguiente renglón. */
@Composable
private fun Contador(medida: MedidaAjustable, alRestar: () -> Unit, alSumar: () -> Unit) = Renglon {
    FlowRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Texto(medida.nombre)
        Row(verticalAlignment = Alignment.CenterVertically) {
            BotonDeCuenta(Res.drawable.ic_menos, "Menos, ${medida.nombre}", medida.puedeRestar, alRestar)
            Texto(
                medida.texto,
                Modifier.widthIn(min = 58.dp).semantics {
                    contentDescription = medida.hablado
                    liveRegion = LiveRegionMode.Polite
                },
                peso = FontWeight.ExtraBold,
                alineado = TextAlign.Center,
            )
            BotonDeCuenta(Res.drawable.ic_mas, "Más, ${medida.nombre}", medida.puedeSumar, alSumar)
        }
    }
}

@Composable
private fun BotonDeCuenta(icono: DrawableResource, nombre: String, activo: Boolean, alTocar: () -> Unit) {
    val color = Tema.colores.texto
    IconButton(
        onClick = alTocar,
        enabled = activo,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = color,
            disabledContentColor = color.copy(alpha = 0.38f),
        ),
    ) {
        Icon(painterResource(icono), contentDescription = nombre, Modifier.size(16.dp))
    }
}

/** Se toca en todo el renglón. */
@Composable
private fun Interruptor(nombre: String, prendido: Boolean, alCambiar: (Boolean) -> Unit) {
    val colores = Tema.colores
    Renglon(Modifier.toggleable(prendido, role = Role.Switch, onValueChange = alCambiar)) {
        Texto(nombre, Modifier.weight(1f).padding(end = 8.dp))
        Switch(
            checked = prendido,
            onCheckedChange = null,
            // Con contenido, el círculo mide lo mismo prendido y apagado.
            thumbContent = { Box(Modifier.size(SwitchDefaults.IconSize)) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colores.interruptorSi,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colores.interruptorNo,
                uncheckedBorderColor = colores.interruptorNo,
            ),
        )
    }
}

@Composable
private fun Renglon(modifier: Modifier = Modifier, contenido: @Composable RowScope.() -> Unit) {
    HorizontalDivider(color = Tema.colores.raya)
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = contenido,
    )
}

@Composable
private fun Texto(
    texto: String,
    modifier: Modifier = Modifier,
    peso: FontWeight = FontWeight.SemiBold,
    color: Color = Tema.colores.texto,
    tamano: Int = 16,
    alineado: TextAlign = TextAlign.Start,
) = Text(
    text = texto,
    modifier = modifier,
    color = color,
    fontFamily = Tema.letras.texto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = (tamano * 1.35f).sp,
    textAlign = alineado,
)

@Preview
@Composable
private fun DeDia() = Muestra(deNoche = false)

@Preview
@Composable
private fun DeNoche() = Muestra(deNoche = true)

@Composable
private fun Muestra(deNoche: Boolean) = PupFocusTema(deNoche) {
    PantallaAjustes(
        estado = EstadoAjustes(
            medidas = listOf(MedidaAjustable(Medida.FOCO, "Concentración", "25 min", "25 minutos", true, true)),
            empiezaSolo = true, ladridos = true, avisos = true, modoNoche = deNoche, sigueAlTelefono = true,
        ),
        cuenta = SinCuenta("Tu avance vive solo en este teléfono."), alVerCuenta = {}, alRestar = {}, alSumar = {}, alEmpezarSolo = {}, alLadrar = {}, alAvisar = {},
        alPonerModoNoche = {}, alElegir = {},
    )
}
