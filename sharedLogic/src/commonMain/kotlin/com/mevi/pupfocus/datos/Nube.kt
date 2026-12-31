package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.cuenta.Falla

interface Nube {
    fun leer(cuenta: String, alLeer: (Map<String, String>, Falla?) -> Unit)

    fun guardar(cuenta: String, textos: Map<String, String>, alTerminar: (Falla?) -> Unit)

    fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit)
}
