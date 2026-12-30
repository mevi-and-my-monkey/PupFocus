package com.mevi.pupfocus.avisos

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mevi.pupfocus.dominio.avisos.Aviso
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos

private const val MAXIMO_DE_AVISOS = 23

class ProgramadorDeAlarmas(private val contexto: Context) : ProgramadorDeAvisos {
    private val alarmas = contexto.getSystemService(AlarmManager::class.java)

    override fun programar(avisos: List<Aviso>) {
        contexto.quitarAvisos()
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

    private fun puedeSerExacta() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmas.canScheduleExactAlarms()
}
