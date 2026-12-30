package com.mevi.pupfocus.avisos

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.mevi.pupfocus.R
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo
import com.mevi.pupfocus.dominio.bloqueo.PantallaDeBloqueo
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.presentacion.bloqueo.TarjetaDeBloqueo
import com.mevi.pupfocus.presentacion.bloqueo.tarjetasDe

private const val ID_DEL_TIEMPO = 2

/** La notificación fija con cuenta regresiva. Cada alarma del ciclo la cambia al tramo que empieza. */
class TiempoEnCurso(private val contexto: Context) : PantallaDeBloqueo {
    override fun mostrar(ciclo: Ciclo?, ahora: Long) {
        val tarjeta = ciclo?.let { tarjetasDe(it, ahora) }?.actual
        if (tarjeta == null) {
            contexto.notificaciones.cancel(ID_DEL_TIEMPO)
        } else {
            contexto.notificaciones.notify(ID_DEL_TIEMPO, notificacion(tarjeta, ahora))
        }
    }

    private fun notificacion(tarjeta: TarjetaDeBloqueo, ahora: Long): Notification {
        return NotificationCompat.Builder(contexto, CANAL_DEL_TIEMPO)
            .setSmallIcon(R.drawable.ic_huella)
            .setColor(VERDE)
            .setContentTitle(tarjeta.titulo)
            .setContentText(tarjeta.detalle)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(centro(tarjeta, ahora, renglones = 1))
            .setCustomBigContentView(centro(tarjeta, ahora, renglones = 2))
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(abrirLaApp(contexto))
            .apply { tarjeta.botones.forEach { addAction(0, it.texto, alTocar(it.accion)) } }
            .build()
    }

    /** Abierta hay más lugar: con letra grande el detalle usa dos renglones. */
    private fun centro(tarjeta: TarjetaDeBloqueo, ahora: Long, renglones: Int): RemoteViews {
        val retrato = if (tarjeta.ramonDuerme) R.drawable.retrato_dormido else R.drawable.retrato_paliacate
        return RemoteViews(contexto.packageName, R.layout.tiempo_en_curso).apply {
            setImageViewBitmap(R.id.retrato, retrato(contexto, retrato, caraAbajo = tarjeta.ramonDuerme).conEsquinas())
            setTextViewText(R.id.titulo, tarjeta.titulo)
            setTextViewText(R.id.detalle, tarjeta.detalle)
            setInt(R.id.detalle, "setMaxLines", renglones)
            val detenido = tarjeta.reloj?.detenido
            val fin = tarjeta.reloj?.fin
            setViewVisibility(R.id.reloj, if (fin != null && detenido == null) View.VISIBLE else View.GONE)
            setViewVisibility(R.id.reloj_detenido, if (detenido != null) View.VISIBLE else View.GONE)
            if (detenido != null) {
                setTextViewText(R.id.reloj_detenido, detenido.texto)
                setContentDescription(R.id.reloj_detenido, detenido.hablado)
            } else if (fin != null) {
                setChronometerCountDown(R.id.reloj, true)
                // El cronómetro de Android cuenta con el tiempo desde que se prendió el teléfono.
                setChronometer(R.id.reloj, SystemClock.elapsedRealtime() + fin - ahora, null, true)
            }
        }
    }

    private fun alTocar(accion: AccionDeBloqueo): PendingIntent = PendingIntent.getBroadcast(
        contexto,
        0,
        // Cada acción es otro intent, así que no se confunden.
        Intent(contexto, AlTocarElTiempo::class.java).setAction(accion.name),
        INMUTABLE,
    )
}
