package com.mevi.pupfocus.datos

import android.content.Context

class AlmacenAndroid(contexto: Context) : Almacen {
    private val preferencias =
        contexto.applicationContext.getSharedPreferences("pupfocus", Context.MODE_PRIVATE)

    override fun leer(clave: String): String? = preferencias.getString(clave, null)

    override fun guardar(clave: String, valor: String?) = preferencias.edit().putString(clave, valor).apply()
}
