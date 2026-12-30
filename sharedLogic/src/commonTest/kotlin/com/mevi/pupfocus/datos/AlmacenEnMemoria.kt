package com.mevi.pupfocus.datos

class AlmacenEnMemoria : Almacen {
    val valores = mutableMapOf<String, String>()

    override fun leer(clave: String): String? = valores[clave]

    override fun guardar(clave: String, valor: String?) {
        if (valor == null) valores.remove(clave) else valores[clave] = valor
    }
}
