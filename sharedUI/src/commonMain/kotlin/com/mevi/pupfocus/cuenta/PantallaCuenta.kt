package com.mevi.pupfocus.cuenta

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.componentes.BotonDeOrilla
import com.mevi.pupfocus.componentes.BotonDeTexto
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.Letras
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.componentes.imagen
import com.mevi.pupfocus.inicio.horaLocal
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.MenuInferior
import com.mevi.pupfocus.presentacion.cuenta.ConCuenta
import com.mevi.pupfocus.presentacion.cuenta.DatoDeLaCuenta
import com.mevi.pupfocus.presentacion.cuenta.EstadoDeLaCopia
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

@Composable
fun PantallaCuenta(
    estado: ConCuenta,
    alReintentar: () -> Unit,
    alCerrarSesion: () -> Unit,
    alPedirBorrar: () -> Unit,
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
            Titulo("Tu cuenta")
            Quien(estado)
            Copia(estado.copia)
            estado.datos.forEach { Dato(it) }
            HorizontalDivider(Modifier.padding(bottom = 14.dp), color = Color.Transparent)
            Botones(estado, alReintentar, alCerrarSesion, alPedirBorrar)
        }
        MenuInferior(Destino.AJUSTES, alElegir, colorActual = colores.texto, colorNormal = colores.tenue)
    }
}

@Composable
private fun Quien(estado: ConCuenta) = Row(
    modifier = Modifier.padding(vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Image(
        painter = imagen("retrato", "corbata"),
        contentDescription = "Ramón con corbata",
        modifier = Modifier.size(96.dp, 108.dp).background(Tinta).padding(7.dp),
        contentScale = ContentScale.Crop,
    )
    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
        Letras(estado.nombre, peso = FontWeight.ExtraBold, tamano = 21)
        if (estado.correo.isNotEmpty()) Letras(estado.correo)
    }
}

/** Verde si todo está guardado; con orilla si todavía no. */
@Composable
private fun Copia(copia: EstadoDeLaCopia) {
    val forma = RoundedCornerShape(20.dp)
    val color = if (copia.guardada) Crema else Tema.colores.texto
    val hora = copia.momento?.let { ", ${horaLocal(it)}" }.orEmpty()
    Column(
        Modifier
            .padding(bottom = 14.dp)
            .fillMaxWidth()
            .then(if (copia.guardada) Modifier.background(Tema.colores.verde, forma) else Modifier.border(2.dp, color, forma))
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Letras(copia.titulo, peso = FontWeight.ExtraBold, color = color, tamano = 18)
        Letras(copia.detalle + hora, color = color)
    }
}

@Composable
private fun Dato(dato: DatoDeLaCuenta) {
    HorizontalDivider(color = Tema.colores.raya)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clearAndSetSemantics { contentDescription = "${dato.nombre}, ${dato.hablado}" },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Letras(dato.nombre, Modifier.weight(1f), peso = FontWeight.SemiBold)
        Letras(dato.valor, peso = FontWeight.ExtraBold)
    }
}

@Composable
private fun Botones(
    estado: ConCuenta,
    alReintentar: () -> Unit,
    alCerrarSesion: () -> Unit,
    alPedirBorrar: () -> Unit,
) = Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    if (estado.copia.puedeReintentar) {
        BotonPrincipal(
            "Intentar de nuevo", alReintentar, Modifier.padding(bottom = 6.dp),
            fondo = Tema.colores.accion, letra = Color.White,
        )
    }
    if (estado.copia.sinInternet) return@Column
    estado.problema?.let {
        Letras(
            it, Modifier.padding(bottom = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
            peso = FontWeight.ExtraBold, color = Tema.colores.alerta,
        )
    }
    BotonDeOrilla("Cerrar sesión", alCerrarSesion, activo = !estado.borrando)
    BotonDeTexto(
        if (estado.borrando) "Borrando tu cuenta" else "Borrar mi cuenta",
        alPedirBorrar, color = Tema.colores.alerta, activo = !estado.borrando,
    )
}

@Preview
@Composable
private fun DeDia() = Muestra(deNoche = false)

@Preview
@Composable
private fun DeNoche() = Muestra(deNoche = true)

@Composable
private fun Muestra(deNoche: Boolean) = PupFocusTema(deNoche) {
    PantallaCuenta(
        ConCuenta(
            nombre = "Sam", correo = "sam@correo.com",
            copia = EstadoDeLaCopia("Todo está guardado", "Última copia: hoy", momento = 0, guardada = true),
            datos = listOf(DatoDeLaCuenta("Racha", "6 días"), DatoDeLaCuenta("Para Ramón", "3 / 5")),
            borrando = false, problema = null,
        ),
        {}, {}, {}, {},
    )
}
