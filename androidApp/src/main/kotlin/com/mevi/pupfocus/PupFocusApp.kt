package com.mevi.pupfocus

import android.app.Application
import com.mevi.pupfocus.avisos.ProgramadorDeAlarmas
import com.mevi.pupfocus.avisos.TiempoEnCurso
import com.mevi.pupfocus.avisos.crearCanales
import com.mevi.pupfocus.cuenta.CuentasDeFirebase
import com.mevi.pupfocus.cuenta.NubeDeFirestore
import com.mevi.pupfocus.cuenta.VentanaDeGoogle
import com.mevi.pupfocus.datos.AlmacenAndroid

class PupFocusApp : Application() {
    private val pantalla = PantallaALaVista()
    val dependencias by lazy {
        Dependencias(
            almacen = AlmacenAndroid(this),
            programador = ProgramadorDeAlarmas(this),
            bloqueo = TiempoEnCurso(this),
            cuentas = CuentasDeFirebase(VentanaDeGoogle(this) { pantalla.actual }),
            nube = NubeDeFirestore(),
        )
    }

    /** Con Inicio a la vista, el aviso solo suena: la pantalla ya cuenta lo mismo. */
    var inicioALaVista = false

    override fun onCreate() {
        super.onCreate()
        crearCanales(this)
        registerActivityLifecycleCallbacks(pantalla)
    }
}
