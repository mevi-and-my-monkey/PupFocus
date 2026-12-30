package com.mevi.pupfocus

import android.app.Application
import com.mevi.pupfocus.avisos.ProgramadorDeAlarmas
import com.mevi.pupfocus.avisos.TiempoEnCurso
import com.mevi.pupfocus.avisos.crearCanales
import com.mevi.pupfocus.datos.AlmacenAndroid

class PupFocusApp : Application() {
    val dependencias by lazy { Dependencias(AlmacenAndroid(this), ProgramadorDeAlarmas(this), TiempoEnCurso(this)) }

    /** Con Inicio a la vista, el aviso solo suena: la pantalla ya cuenta lo mismo. */
    var inicioALaVista = false

    override fun onCreate() {
        super.onCreate()
        crearCanales(this)
    }
}
