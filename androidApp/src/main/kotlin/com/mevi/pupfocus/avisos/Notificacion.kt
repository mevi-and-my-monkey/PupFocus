package com.mevi.pupfocus.avisos

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import com.mevi.pupfocus.MainActivity
import com.mevi.pupfocus.R
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso
import com.mevi.pupfocus.dominio.avisos.Aviso
import com.mevi.pupfocus.dominio.avisos.Sonido

private const val VERDE = 0xFF1F4D45.toInt()
private const val ID = 1
private const val SIN_SONIDO = NotificationCompat.DEFAULT_LIGHTS or NotificationCompat.DEFAULT_VIBRATE
private const val INMUTABLE = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

fun mostrarAviso(contexto: Context, aviso: Aviso) {
    val notificacion = NotificationCompat.Builder(contexto, aviso.sonido.canal)
        .setSmallIcon(R.drawable.ic_huella)
        .setLargeIcon(retrato(contexto))
        .setColor(VERDE)
        .setContentTitle(aviso.titulo)
        .setContentText(aviso.texto)
        .setStyle(NotificationCompat.BigTextStyle().bigText(aviso.texto))
        .setWhen(aviso.cuando)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        // Antes de Android 8 no hay canales y el sonido va aquí.
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setDefaults(if (aviso.sonido == Sonido.NINGUNO) SIN_SONIDO else NotificationCompat.DEFAULT_ALL)
        .setContentIntent(abrirLaApp(contexto))
        .setAutoCancel(true)
        .apply { aviso.acciones.forEach { addAction(0, it.texto, alTocar(contexto, it, aviso.cuando)) } }
        .build()
    contexto.notificaciones.notify(aviso.cuando.toString(), ID, notificacion)
}

fun Context.quitarAviso(cuando: Long) = notificaciones.cancel(cuando.toString(), ID)

private val Context.notificaciones get() = getSystemService(NotificationManager::class.java)

private fun abrirLaApp(contexto: Context): PendingIntent = PendingIntent.getActivity(
    contexto,
    0,
    Intent(contexto, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    INMUTABLE,
)

private fun alTocar(contexto: Context, accion: AccionDeAviso, avisoDe: Long): PendingIntent =
    PendingIntent.getBroadcast(
        contexto,
        avisoDe.hashCode(),
        Intent(contexto, AlTocarUnBoton::class.java).conAccion(accion, avisoDe),
        INMUTABLE,
    )

/** Solo la cara: Android recorta la imagen en cuadro. */
private fun retrato(contexto: Context): Bitmap {
    val completo = BitmapFactory.decodeResource(contexto.resources, R.drawable.retrato_paliacate)
    return Bitmap.createBitmap(completo, 0, 0, completo.width, completo.width)
}
