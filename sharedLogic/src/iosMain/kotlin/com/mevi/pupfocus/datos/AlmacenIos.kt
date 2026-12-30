package com.mevi.pupfocus.datos

import platform.Foundation.NSUserDefaults

class AlmacenIos : Almacen {
    private val valores = NSUserDefaults.standardUserDefaults

    override fun leer(clave: String): String? = valores.stringForKey(clave)

    override fun guardar(clave: String, valor: String?) =
        if (valor == null) valores.removeObjectForKey(clave) else valores.setObject(valor, forKey = clave)
}
