package com.mevi.pupfocus.avisos

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Shader
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import com.mevi.pupfocus.MainActivity
import com.mevi.pupfocus.R
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso
import com.mevi.pupfocus.dominio.avisos.Aviso
import com.mevi.pupfocus.dominio.avisos.Sonido

internal const val VERDE = 0xFF1F4D45.toInt()
private const val ID_DEL_AVISO = 1
private const val SIN_SONIDO = NotificationCompat.DEFAULT_LIGHTS or NotificationCompat.DEFAULT_VIBRATE
internal const val INMUTABLE = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

fun mostrarAviso(contexto: Context, aviso: Aviso) {
    val notificacion = NotificationCompat.Builder(contexto, aviso.sonido.canal)
        .setSmallIcon(R.drawable.ic_huella)
        .setLargeIcon(retrato(contexto, R.drawable.retrato_paliacate))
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
    contexto.notificaciones.notify(aviso.cuando.toString(), ID_DEL_AVISO, notificacion)
}

fun Context.quitarAviso(cuando: Long) = notificaciones.cancel(cuando.toString(), ID_DEL_AVISO)

/** El tiempo en curso se queda: ese lo cambia TiempoEnCurso. */
fun Context.quitarAvisos() = notificaciones.activeNotifications
    .filter { it.id == ID_DEL_AVISO }
    .forEach { notificaciones.cancel(it.tag, it.id) }

internal val Context.notificaciones get() = getSystemService(NotificationManager::class.java)

internal fun abrirLaApp(contexto: Context): PendingIntent = PendingIntent.getActivity(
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

/** Solo la cara: Android recorta la imagen en cuadro. Dormido, la cara está abajo. */
internal fun retrato(contexto: Context, @DrawableRes cual: Int, caraAbajo: Boolean = false): Bitmap {
    val completo = BitmapFactory.decodeResource(contexto.resources, cual)
    val desde = if (caraAbajo) completo.height - completo.width else 0
    return Bitmap.createBitmap(completo, 0, desde, completo.width, completo.width)
}

/** En nuestro propio diseño, Android ya no redondea la imagen. */
internal fun Bitmap.conEsquinas(): Bitmap {
    val salida = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = BitmapShader(this@conEsquinas, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }
    val esquina = width * 0.2f
    Canvas(salida).drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), esquina, esquina, pincel)
    return salida
}
