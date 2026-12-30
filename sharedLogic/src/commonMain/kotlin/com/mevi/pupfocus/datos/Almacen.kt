package com.mevi.pupfocus.datos

/** Textos guardados en el teléfono. Cada plataforma pone el suyo. */
interface Almacen {
    fun leer(clave: String): String?

    /** Con null borra lo guardado. */
    fun guardar(clave: String, valor: String?)
}
