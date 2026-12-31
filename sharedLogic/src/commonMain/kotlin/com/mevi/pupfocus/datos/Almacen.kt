package com.mevi.pupfocus.datos

interface Almacen {
    fun leer(clave: String): String?

    fun guardar(clave: String, valor: String?)
}
