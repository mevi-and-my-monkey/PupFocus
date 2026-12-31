package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.perfil.Perfil
import com.mevi.pupfocus.dominio.perfil.RepositorioDePerfil
import kotlinx.serialization.Serializable

class PerfilEnAlmacen(private val almacen: Almacen) : RepositorioDePerfil {
    override fun leer(): Perfil = almacen.leerJson(CLAVE, PerfilGuardado.serializer()) {
        Perfil(it.nombre, it.conoceLaApp)
    } ?: Perfil()

    override fun guardar(perfil: Perfil) =
        almacen.guardarJson(CLAVE, PerfilGuardado.serializer(), PerfilGuardado(perfil.nombre, perfil.conoceLaApp))

    private companion object {
        const val CLAVE = "perfil"
    }
}

@Serializable
private data class PerfilGuardado(val nombre: String, val conoceLaApp: Boolean)
