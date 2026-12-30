package com.mevi.pupfocus.avisos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mevi.pupfocus.PupFocusApp
import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.dominio.avisos.Sonido

class AlLlegarElAviso : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        val aviso = intent.aviso() ?: return
        when {
            !contexto.app.inicioALaVista -> mostrarAviso(contexto, aviso)
            aviso.sonido != Sonido.NINGUNO -> sonar(contexto)
        }
    }
}

class AlTocarUnBoton : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        val accion = intent.accionDeAviso ?: return
        contexto.control.responder(accion, intent.avisoDe, horaDelTelefono())
        // Un aviso viejo no cambia el plan, pero al tocarlo también se quita.
        contexto.quitarAviso(intent.avisoDe)
    }
}

/** Android borra las alarmas al reiniciar el teléfono. */
class AlReiniciar : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        contexto.control.reprogramarAvisos(horaDelTelefono())
    }
}

private val Context.app get() = applicationContext as PupFocusApp
private val Context.control: ControlDelCiclo get() = app.dependencias.control
