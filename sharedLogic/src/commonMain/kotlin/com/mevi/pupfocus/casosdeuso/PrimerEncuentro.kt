package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.perfil.RepositorioDePerfil
import com.mevi.pupfocus.dominio.perfil.conNombre

class PrimerEncuentro(private val perfiles: RepositorioDePerfil) {
    fun yaPaso(): Boolean = perfiles.leer().conoceLaApp
    fun nombre(): String = perfiles.leer().nombre

    fun terminar(nombre: String = "") {
        val perfil = perfiles.leer()
        perfiles.guardar((if (nombre.isBlank()) perfil else perfil.conNombre(nombre)).copy(conoceLaApp = true))
    }

    fun darPorHecho() = terminar()

    fun nombrarSiFalta(nombre: String) {
        val perfil = perfiles.leer()
        if (perfil.nombre.isEmpty()) perfiles.guardar(perfil.conNombre(nombre))
    }
}
