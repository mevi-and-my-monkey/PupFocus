package com.mevi.pupfocus

import android.app.Application
import com.mevi.pupfocus.datos.AlmacenAndroid

class PupFocusApp : Application() {
    val dependencias by lazy { Dependencias(AlmacenAndroid(this)) }
}
