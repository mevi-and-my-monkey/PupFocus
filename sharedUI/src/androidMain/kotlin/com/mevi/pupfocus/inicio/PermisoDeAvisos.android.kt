package com.mevi.pupfocus.inicio

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/** Antes de Android 13 los avisos no necesitan permiso. */
@Composable
actual fun pedirPermisoDeAvisos(alResponder: () -> Unit): () -> Unit {
    val pregunta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { alResponder() }
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pregunta.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            alResponder()
        }
    }
}
