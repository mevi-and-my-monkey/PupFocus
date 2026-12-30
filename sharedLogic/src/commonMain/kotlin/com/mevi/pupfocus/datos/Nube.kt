package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.cuenta.Falla

/**
 * Textos guardados en la cuenta, cada uno con su clave. Cada plataforma pone el suyo.
 * Avisa siempre al terminar, en el hilo de la pantalla, también sin internet.
 */
interface Nube {
    /** Todo lo de esa cuenta. Vacío si no hay nada. */
    fun leer(cuenta: String, alTerminar: (Map<String, String>, Falla?) -> Unit)

    /** Cambia solo esas claves, todas o ninguna. */
    fun guardar(cuenta: String, textos: Map<String, String>, alTerminar: (Falla?) -> Unit)

    fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit)
}
