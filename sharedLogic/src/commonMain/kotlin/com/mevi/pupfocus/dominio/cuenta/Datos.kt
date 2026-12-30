package com.mevi.pupfocus.dominio.cuenta

const val MINIMO_DE_CONTRASENA = 8

/** Lo que hay que corregir antes de mandar los datos. */
enum class DatoPorCorregir { CORREO, CONTRASENA_VACIA, CONTRASENA_CORTA, CONTRASENAS_DISTINTAS }

/** null si ya se puede crear la cuenta. Se revisa en el orden en que se escribe. */
fun revisarAlta(correo: String, contrasena: String, repetida: String): DatoPorCorregir? = when {
    !esCorreo(correo) -> DatoPorCorregir.CORREO
    contrasena.length < MINIMO_DE_CONTRASENA -> DatoPorCorregir.CONTRASENA_CORTA
    contrasena != repetida -> DatoPorCorregir.CONTRASENAS_DISTINTAS
    else -> null
}

/** Al entrar no se pide el mínimo: si la contraseña no es, lo dice el servicio. */
fun revisarEntrada(correo: String, contrasena: String): DatoPorCorregir? = when {
    !esCorreo(correo) -> DatoPorCorregir.CORREO
    contrasena.isEmpty() -> DatoPorCorregir.CONTRASENA_VACIA
    else -> null
}

fun esCorreo(texto: String): Boolean = CORREO.matches(texto.trim())

/** Solo descarta lo que seguro está mal; si el correo existe lo sabe el servicio. */
private val CORREO = Regex("""[^\s@]+@[^\s@.]+(\.[^\s@.]+)+""")
