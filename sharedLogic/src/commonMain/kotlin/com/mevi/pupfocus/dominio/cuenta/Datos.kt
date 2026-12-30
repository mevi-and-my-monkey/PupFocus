package com.mevi.pupfocus.dominio.cuenta

const val MINIMO_DE_CONTRASENA = 8

enum class DatoPorCorregir { CORREO, CONTRASENA_VACIA, CONTRASENA_CORTA, CONTRASENAS_DISTINTAS }

fun revisarAlta(correo: String, contrasena: String, repetida: String): DatoPorCorregir? = when {
    !esCorreo(correo) -> DatoPorCorregir.CORREO
    contrasena.length < MINIMO_DE_CONTRASENA -> DatoPorCorregir.CONTRASENA_CORTA
    contrasena != repetida -> DatoPorCorregir.CONTRASENAS_DISTINTAS
    else -> null
}

fun revisarEntrada(correo: String, contrasena: String): DatoPorCorregir? = when {
    !esCorreo(correo) -> DatoPorCorregir.CORREO
    contrasena.isEmpty() -> DatoPorCorregir.CONTRASENA_VACIA
    else -> null
}

fun esCorreo(texto: String): Boolean = CORREO.matches(texto.trim())

private val CORREO = Regex("""[^\s@]+@[^\s@.]+(\.[^\s@.]+)+""")
