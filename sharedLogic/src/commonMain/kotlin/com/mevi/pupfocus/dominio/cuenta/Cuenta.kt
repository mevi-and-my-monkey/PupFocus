package com.mevi.pupfocus.dominio.cuenta

data class Cuenta(val id: String, val correo: String, val nombre: String = "")

enum class Acceso { GOOGLE, APPLE }

val ACCESOS: List<Acceso> = listOf(Acceso.GOOGLE)

const val ENTRADA_RECIENTE_MS = 4 * 60_000L

enum class Falla {
    SIN_INTERNET,
    CORREO_OCUPADO,
    DATOS_INCORRECTOS,
    CONTRASENA_DEBIL,
    MUCHOS_INTENTOS,

    ENTRAR_DE_NUEVO,

    CANCELADO,

    SIN_CUENTA_DE_GOOGLE,
    OTRA,
}

interface ServicioDeCuentas {
    fun actual(): Cuenta?

    fun crear(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit)
    fun entrar(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit)
    fun entrarCon(acceso: Acceso, alTerminar: (Falla?) -> Unit)
    fun mandarCorreoDeContrasena(correo: String, alTerminar: (Falla?) -> Unit)
    fun cerrar()

    fun revisarSesion(alTerminar: (Falla?, Long) -> Unit)
    fun borrar(alTerminar: (Falla?) -> Unit)
}
