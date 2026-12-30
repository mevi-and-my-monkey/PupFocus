package com.mevi.pupfocus

import android.app.Application
import com.mevi.pupfocus.avisos.ProgramadorDeAlarmas
import com.mevi.pupfocus.avisos.TiempoEnCurso
import com.mevi.pupfocus.avisos.crearCanales
import com.mevi.pupfocus.datos.AlmacenAndroid
import com.mevi.pupfocus.datos.NubeDeMuestra

class PupFocusApp : Application() {
    /** Se cambia por Firebase al conectarlo. */
    private val nube = NubeDeMuestra()
    val dependencias by lazy {
        Dependencias(AlmacenAndroid(this), ProgramadorDeAlarmas(this), TiempoEnCurso(this), cuentas = nube, nube)
    }

    /** Con Inicio a la vista, el aviso solo suena: la pantalla ya cuenta lo mismo. */
    var inicioALaVista = false

    override fun onCreate() {
        super.onCreate()
        crearCanales(this)
    }
}
