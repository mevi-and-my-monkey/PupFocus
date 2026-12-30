package com.mevi.pupfocus.dominio.perfil

private const val MAXIMO_DE_LETRAS = 30

/** nombre queda vacío si la persona no lo dijo. */
data class Perfil(val nombre: String = "", val conoceLaApp: Boolean = false)

/** Sin espacios de más y con un largo que cabe en la pantalla. */
fun Perfil.conNombre(escrito: String): Perfil =
    copy(nombre = escrito.trim().replace(Regex("\\s+"), " ").take(MAXIMO_DE_LETRAS).trim())

interface RepositorioDePerfil {
    fun leer(): Perfil
    fun guardar(perfil: Perfil)
}
