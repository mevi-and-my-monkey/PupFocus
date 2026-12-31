package com.mevi.pupfocus.avisos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mevi.pupfocus.PupFocusApp
import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.datos.horaDelTelefono
import com.mevi.pupfocus.dominio.avisos.Sonido
import com.mevi.pupfocus.dominio.bloqueo.AccionDeBloqueo

class AlLlegarElAviso : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        val aviso = intent.aviso() ?: return
        when {
            !contexto.app.inicioALaVista -> mostrarAviso(contexto, aviso)
            aviso.sonido != Sonido.NINGUNO -> sonar(contexto)
        }
        contexto.control.actualizarBloqueo(horaDelTelefono())
    }
}

class AlTocarUnBoton : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        val accion = intent.accionDeAviso ?: return
        contexto.control.responder(accion, intent.avisoDe, horaDelTelefono())
        contexto.quitarAviso(intent.avisoDe)
    }
}

class AlTocarElTiempo : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        val accion = AccionDeBloqueo.entries.find { it.name == intent.action } ?: return
        contexto.control.responder(accion, horaDelTelefono())
    }
}

class AlReiniciar : BroadcastReceiver() {
    override fun onReceive(contexto: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        contexto.control.reprogramarAvisos(horaDelTelefono())
    }
}

private val Context.app get() = applicationContext as PupFocusApp
private val Context.control: ControlDelCiclo get() = app.dependencias.control
