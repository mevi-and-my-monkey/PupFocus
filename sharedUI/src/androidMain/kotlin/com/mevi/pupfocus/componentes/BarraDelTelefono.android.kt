package com.mevi.pupfocus.componentes

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mevi.pupfocus.tema.Tema

@Composable
actual fun BarraDelTelefono() {
    val ventana = LocalActivity.current?.window ?: return
    val deNoche = Tema.deNoche
    // Al volver a crear la pantalla, Android pone los suyos después: por eso se espera a que esté lista.
    LifecycleResumeEffect(ventana, deNoche) {
        WindowCompat.getInsetsController(ventana, ventana.decorView).apply {
            isAppearanceLightStatusBars = !deNoche
            isAppearanceLightNavigationBars = !deNoche
        }
        onPauseOrDispose {}
    }
}
