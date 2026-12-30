package com.mevi.pupfocus.avisos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.mevi.pupfocus.dominio.avisos.Sonido

/**
 * Un canal por sonido. Android no deja cambiar el sonido de un canal ya creado:
 * cuando lleguen los ladridos hay que cambiar también el id.
 */
val Sonido.canal: String
    get() = when (this) {
        Sonido.DESCANSO -> "descanso"
        Sonido.UN_MINUTO -> "un_minuto"
        Sonido.SESION -> "sesion"
        Sonido.NINGUNO -> "sin_sonido"
    }

private val Sonido.nombreDelCanal: String
    get() = when (this) {
        Sonido.DESCANSO -> "Empieza el descanso"
        Sonido.UN_MINUTO -> "Falta 1 minuto"
        Sonido.SESION -> "Empieza la sesión"
        Sonido.NINGUNO -> "Sin ladridos"
    }

/** Suena el aviso, no el contador. Con importancia normal, el teléfono lo muestra también bloqueado. */
const val CANAL_DEL_TIEMPO = "tiempo"

fun crearCanales(contexto: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    contexto.getSystemService(NotificationManager::class.java).createNotificationChannels(
        Sonido.entries.map {
            NotificationChannel(it.canal, it.nombreDelCanal, NotificationManager.IMPORTANCE_HIGH).apply {
                if (it == Sonido.NINGUNO) setSound(null, null)
            }
        } + NotificationChannel(CANAL_DEL_TIEMPO, "Tiempo en curso", NotificationManager.IMPORTANCE_DEFAULT).apply {
            setSound(null, null)
            setShowBadge(false)
        },
    )
}
