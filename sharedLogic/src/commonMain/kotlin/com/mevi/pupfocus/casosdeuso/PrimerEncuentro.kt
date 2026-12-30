package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.perfil.RepositorioDePerfil
import com.mevi.pupfocus.dominio.perfil.conNombre

/** La primera vez que la persona abre la app, y el nombre que dijo entonces. */
class PrimerEncuentro(private val perfiles: RepositorioDePerfil) {
    fun yaPaso(): Boolean = perfiles.leer().conoceLaApp
    fun nombre(): String = perfiles.leer().nombre

    fun terminar(nombre: String = "") = perfiles.guardar(perfiles.leer().conNombre(nombre).copy(conoceLaApp = true))
}
