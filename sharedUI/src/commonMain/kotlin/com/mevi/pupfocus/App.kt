package com.mevi.pupfocus

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.tema.Dia
import com.mevi.pupfocus.tema.Noche
import org.jetbrains.compose.resources.Font
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.young_serif

@Composable
@Preview
fun App() {
    val colores = if (isSystemInDarkTheme()) Noche else Dia
    Box(
        modifier = Modifier.fillMaxSize().background(colores.pared),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "PupFocus",
            color = colores.texto,
            fontFamily = FontFamily(Font(Res.font.young_serif)),
            fontSize = 47.sp,
        )
    }
}
