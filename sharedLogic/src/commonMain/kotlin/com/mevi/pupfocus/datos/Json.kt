package com.mevi.pupfocus.datos

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

/** null si no hay nada o si lo guardado no se entiende: la app sigue como nueva en vez de cerrarse. */
internal fun <G, T> Almacen.leerJson(clave: String, formato: KSerializer<G>, convertir: (G) -> T): T? =
    leer(clave)?.let { texto ->
        try {
            convertir(json.decodeFromString(formato, texto))
        } catch (_: IllegalArgumentException) {
            null
        }
    }

internal fun <G> Almacen.guardarJson(clave: String, formato: KSerializer<G>, valor: G) =
    guardar(clave, json.encodeToString(formato, valor))
