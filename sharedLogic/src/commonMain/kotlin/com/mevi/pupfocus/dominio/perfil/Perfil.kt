package com.mevi.pupfocus.dominio.perfil

private const val MAXIMO_DE_LETRAS = 30

data class Perfil(val nombre: String = "", val conoceLaApp: Boolean = false)

fun Perfil.conNombre(escrito: String): Perfil =
    copy(nombre = escrito.trim().replace(Regex("\\s+"), " ").take(MAXIMO_DE_LETRAS).trim())

interface RepositorioDePerfil {
    fun leer(): Perfil
    fun guardar(perfil: Perfil)
}
