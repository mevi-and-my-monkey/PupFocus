package com.mevi.pupfocus.avisos

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun recordarPermisoDeAvisos(): PermisoDeAvisos {
    val actividad = checkNotNull(LocalActivity.current) { "Los avisos se piden desde una pantalla" }
    val permiso = remember(actividad) { PermisoDelTelefono(actividad) }
    val pregunta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permiso.alCerrarLaPregunta()
    }
    permiso.preguntar = { pregunta.launch(Manifest.permission.POST_NOTIFICATIONS) }
    return permiso
}

/** Antes de Android 13 los avisos no necesitan permiso, pero se pueden apagar en los ajustes. */
private class PermisoDelTelefono(private val actividad: Activity) : PermisoDeAvisos {
    var preguntar: () -> Unit = {}
    private var alCerrar: () -> Unit = {}
    private val sePregunta = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    override val concedido: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.N ||
            actividad.getSystemService(NotificationManager::class.java).areNotificationsEnabled()

    override fun pedir(alResponder: () -> Unit) {
        if (sePregunta && !concedido) {
            alCerrar = alResponder
            preguntar()
        } else {
            alResponder()
        }
    }

    override fun activar(alResponder: () -> Unit) {
        val yaDijoQueNo = dijoQueNoUnaVez()
        pedir {
            alResponder()
            // Tras el primer "no", Android todavía puede preguntar otra vez.
            if (!concedido && !yaDijoQueNo && !dijoQueNoUnaVez()) abrirAjustes()
        }
    }

    fun alCerrarLaPregunta() = alCerrar()

    private fun dijoQueNoUnaVez() =
        sePregunta && actividad.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)

    private fun abrirAjustes() = actividad.startActivity(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, actividad.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", actividad.packageName, null))
        },
    )
}
