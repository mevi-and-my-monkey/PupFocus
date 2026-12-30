package com.mevi.pupfocus.progreso

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonDeIcono
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.inicio.horaLocal
import com.mevi.pupfocus.navegacion.Destino
import com.mevi.pupfocus.navegacion.MenuInferior
import com.mevi.pupfocus.presentacion.progreso.BloqueDelHistorial
import com.mevi.pupfocus.presentacion.progreso.DiaDelHistorial
import com.mevi.pupfocus.presentacion.progreso.EstadoHistorial
import com.mevi.pupfocus.presentacion.progreso.Filtro
import com.mevi.pupfocus.tema.ColoresDeLibros
import com.mevi.pupfocus.tema.Tema
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_atras

@Composable
fun PantallaHistorial(
    estado: EstadoHistorial,
    alFiltrar: (Actividad?) -> Unit,
    alRegresar: () -> Unit,
    alElegir: (Destino) -> Unit,
) {
    val colores = Tema.colores
    Column(Modifier.fillMaxSize().background(colores.pared).safeDrawingPadding()) {
        Row(Modifier.padding(start = 10.dp, top = 10.dp, end = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            BotonDeIcono(Res.drawable.ic_atras, "Regresar", alRegresar)
            Titulo("Historial")
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
            item { Filtros(estado.filtros, alFiltrar) }
            if (estado.dias.isEmpty()) {
                item { Texto("Aquí todavía no hay nada, y está bien.", Modifier.padding(top = 24.dp)) }
            }
            items(estado.dias, key = { it.dia }) { Dia(it) }
        }
        MenuInferior(Destino.PROGRESO, alElegir, colorActual = colores.texto, colorNormal = colores.tenue)
    }
}

@Composable
private fun Filtros(filtros: List<Filtro>, alFiltrar: (Actividad?) -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    val colores = Tema.colores
    // Con letra muy grande pasan a otro renglón.
    FlowRow(
        modifier = Modifier.padding(top = 12.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        filtros.forEach { filtro ->
            Box(
                modifier = Modifier
                    .clip(forma)
                    .background(if (filtro.elegido) colores.texto else Color.Transparent)
                    .border(2.dp, colores.texto, forma)
                    .selectable(filtro.elegido, role = Role.RadioButton) { alFiltrar(filtro.actividad) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Texto(filtro.nombre, peso = FontWeight.ExtraBold, color = if (filtro.elegido) colores.pared else colores.texto, tamano = 14)
            }
        }
    }
}

@Composable
private fun Dia(dia: DiaDelHistorial) {
    Column(Modifier.padding(top = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).semantics(mergeDescendants = true) { heading() },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(dia.nombre, Modifier.weight(1f), Tema.colores.texto, fontSize = 24.sp, fontFamily = Tema.letras.titulo, lineHeight = 28.sp)
            Texto(dia.total, tamano = 15)
        }
        dia.bloques.forEach { bloque ->
            HorizontalDivider(color = Tema.colores.raya)
            BloqueDeSesiones(bloque)
        }
    }
}

@Composable
private fun BloqueDeSesiones(bloque: BloqueDelHistorial) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp, 34.dp).background(ColoresDeLibros.de(bloque.actividad), RoundedCornerShape(3.dp)))
        Column(Modifier.weight(1f)) {
            Texto(bloque.nombre, peso = FontWeight.ExtraBold)
            Texto("${horaLocal(bloque.inicio)}, ${bloque.sesiones}", tamano = 14)
        }
        Texto(bloque.duracion, peso = FontWeight.ExtraBold)
    }
}

@Composable
private fun Texto(
    texto: String,
    modifier: Modifier = Modifier,
    peso: FontWeight = FontWeight.Medium,
    color: Color = Tema.colores.texto,
    tamano: Int = 16,
) = Text(
    text = texto,
    modifier = modifier,
    color = color,
    fontFamily = Tema.letras.texto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = (tamano * 1.3f).sp,
)
