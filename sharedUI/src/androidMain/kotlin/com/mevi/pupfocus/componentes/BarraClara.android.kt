package com.mevi.pupfocus.componentes

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mevi.pupfocus.tema.Tema

@Composable
actual fun BarraClara() {
    val ventana = LocalActivity.current?.window ?: return
    val deNoche = Tema.deNoche
    LifecycleResumeEffect(ventana, deNoche) {
        val barra = WindowCompat.getInsetsController(ventana, ventana.decorView)
        barra.isAppearanceLightStatusBars = false
        onPauseOrDispose { barra.isAppearanceLightStatusBars = !deNoche }
    }
}
