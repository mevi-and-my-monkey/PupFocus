package com.mevi.pupfocus.avisos

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mevi.pupfocus.dominio.avisos.Aviso
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos

/** Los de un ciclo de 8 sesiones, el más largo que se puede elegir. */
private const val MAXIMO_DE_AVISOS = 23

/** Una alarma por aviso, numeradas desde 0. Llegan aunque la app esté cerrada. */
class ProgramadorDeAlarmas(private val contexto: Context) : ProgramadorDeAvisos {
    private val alarmas = contexto.getSystemService(AlarmManager::class.java)

    override fun programar(avisos: List<Aviso>) {
        // Los que ya se mostraron hablan del plan anterior.
        contexto.getSystemService(NotificationManager::class.java).cancelAll()
        cancelarLasAnteriores()
        avisos.forEachIndexed { numero, aviso ->
            val alLlegar = PendingIntent.getBroadcast(
                contexto,
                numero,
                intent().conAviso(aviso),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            if (puedeSerExacta()) {
                alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, aviso.cuando, alLlegar)
            } else {
                alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, aviso.cuando, alLlegar)
            }
        }
    }

    /** Revisa todos los números: Android puede olvidar el de un aviso que ya sonó y dejar un hueco. */
    private fun cancelarLasAnteriores() = repeat(MAXIMO_DE_AVISOS) { numero ->
        val anterior = PendingIntent.getBroadcast(
            contexto,
            numero,
            intent(),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (anterior != null) {
            alarmas.cancel(anterior)
            anterior.cancel()
        }
    }

    private fun intent() = Intent(contexto, AlLlegarElAviso::class.java)

    /** Solo en Android 12 la persona puede quitar este permiso. */
    private fun puedeSerExacta() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmas.canScheduleExactAlarms()
}
