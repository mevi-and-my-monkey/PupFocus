package com.mevi.pupfocus.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.figtree_bold
import pupfocus.sharedui.generated.resources.figtree_extrabold
import pupfocus.sharedui.generated.resources.figtree_medium
import pupfocus.sharedui.generated.resources.figtree_regular
import pupfocus.sharedui.generated.resources.figtree_semibold
import pupfocus.sharedui.generated.resources.young_serif

/** titulo es Young Serif; texto es Figtree. */
@Immutable
data class Letras(val titulo: FontFamily, val texto: FontFamily)

private val LocalColores = staticCompositionLocalOf { Dia }
private val LocalLetras = staticCompositionLocalOf { Letras(FontFamily.Serif, FontFamily.Default) }
private val LocalDeNoche = staticCompositionLocalOf { false }

object Tema {
    val colores: Colores @Composable get() = LocalColores.current
    val letras: Letras @Composable get() = LocalLetras.current
    val deNoche: Boolean @Composable get() = LocalDeNoche.current
}

@Composable
fun PupFocusTema(deNoche: Boolean = isSystemInDarkTheme(), contenido: @Composable () -> Unit) {
    val letras = Letras(
        titulo = FontFamily(Font(Res.font.young_serif)),
        texto = FontFamily(
            Font(Res.font.figtree_regular, FontWeight.Normal),
            Font(Res.font.figtree_medium, FontWeight.Medium),
            Font(Res.font.figtree_semibold, FontWeight.SemiBold),
            Font(Res.font.figtree_bold, FontWeight.Bold),
            Font(Res.font.figtree_extrabold, FontWeight.ExtraBold),
        ),
    )
    CompositionLocalProvider(
        LocalColores provides if (deNoche) Noche else Dia,
        LocalLetras provides letras,
        LocalDeNoche provides deNoche,
    ) {
        MaterialTheme(content = contenido)
    }
}
