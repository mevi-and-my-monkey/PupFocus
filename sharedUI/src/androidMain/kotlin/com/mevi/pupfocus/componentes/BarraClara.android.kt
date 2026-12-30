package com.mevi.pupfocus.componentes

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.core.view.WindowCompat
import com.mevi.pupfocus.tema.Tema

@Composable
actual fun BarraClara() {
    val ventana = LocalActivity.current?.window ?: return
    val deNoche = Tema.deNoche
    DisposableEffect(ventana, deNoche) {
        val barra = WindowCompat.getInsetsController(ventana, ventana.decorView)
        barra.isAppearanceLightStatusBars = false
        onDispose { barra.isAppearanceLightStatusBars = !deNoche }
    }
}
