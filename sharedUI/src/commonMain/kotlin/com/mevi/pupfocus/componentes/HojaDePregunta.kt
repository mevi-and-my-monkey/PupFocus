package com.mevi.pupfocus.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Tema

/** Una pregunta que sale de abajo, con sus botones. Tocar afuera la cierra. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaDePregunta(
    pregunta: String,
    explicacion: String,
    alCerrar: () -> Unit,
    botones: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = Tema.colores.hoja,
        contentColor = Tema.colores.texto,
        scrimColor = Color.Black.copy(alpha = 0.42f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = pregunta,
                modifier = Modifier.semantics { heading() },
                fontFamily = Tema.letras.titulo,
                fontSize = 31.sp,
                lineHeight = 33.sp,
                style = TextStyle(lineBreak = LineBreak.Heading),
            )
            Text(
                text = explicacion,
                modifier = Modifier.padding(bottom = 6.dp),
                fontFamily = Tema.letras.texto,
                fontSize = 16.sp,
                lineHeight = 23.sp,
            )
            botones()
        }
    }
}
