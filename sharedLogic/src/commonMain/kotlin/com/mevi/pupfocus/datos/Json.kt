package com.mevi.pupfocus.datos

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

internal fun <G, T> Almacen.leerJson(clave: String, formato: KSerializer<G>, convertir: (G) -> T): T? =
    leer(clave)?.let { desdeJson(it, formato, convertir) }

internal fun <G> Almacen.guardarJson(clave: String, formato: KSerializer<G>, valor: G) =
    guardar(clave, aJson(formato, valor))

internal fun <G, T> desdeJson(texto: String, formato: KSerializer<G>, convertir: (G) -> T): T? = try {
    convertir(json.decodeFromString(formato, texto))
} catch (_: IllegalArgumentException) {
    null
}

internal fun <G> aJson(formato: KSerializer<G>, valor: G): String = json.encodeToString(formato, valor)
