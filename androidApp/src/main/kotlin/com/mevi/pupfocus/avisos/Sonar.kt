package com.mevi.pupfocus.avisos

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager

fun sonar(contexto: Context) {
    val notificaciones = contexto.getSystemService(NotificationManager::class.java)
    val sinMolestar = notificaciones.currentInterruptionFilter > NotificationManager.INTERRUPTION_FILTER_ALL
    if (sinMolestar || !notificaciones.areNotificationsEnabled()) return
    val sonido = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: return
    RingtoneManager.getRingtone(contexto.applicationContext, sonido)?.apply {
        audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
        play()
    }
}
