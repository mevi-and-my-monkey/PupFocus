package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.premios.Prenda
import com.mevi.pupfocus.dominio.rincon.RepositorioDeRincon
import com.mevi.pupfocus.dominio.rincon.Rincon
import kotlinx.serialization.Serializable

class RinconEnAlmacen(private val almacen: Almacen) : RepositorioDeRincon {
    override fun leer(): Rincon = almacen.leerJson(CLAVE, RinconGuardado.serializer()) { guardado ->
        Rincon(guardado.quitados, guardado.ropa.map(Prenda::valueOf).toSet())
    } ?: Rincon()

    override fun guardar(rincon: Rincon) = almacen.guardarJson(
        CLAVE,
        RinconGuardado.serializer(),
        RinconGuardado(rincon.quitados, rincon.ropa.map { it.name }.toSet()),
    )

    private companion object {
        const val CLAVE = "rincon"
    }
}

@Serializable
private data class RinconGuardado(val quitados: Set<String>, val ropa: Set<String>)
