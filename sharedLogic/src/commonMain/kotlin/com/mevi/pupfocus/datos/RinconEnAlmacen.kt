package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.premios.Prenda
import com.mevi.pupfocus.dominio.rincon.RepositorioDeRincon
import com.mevi.pupfocus.dominio.rincon.Rincon
import kotlinx.serialization.Serializable

class RinconEnAlmacen(private val almacen: Almacen) : RepositorioDeRincon {
    override fun leer(): Rincon = almacen.leerJson(CLAVE, RinconGuardado.serializer(), RinconGuardado::aRincon)
        ?: Rincon()

    override fun guardar(rincon: Rincon) = almacen.guardarJson(CLAVE, RinconGuardado.serializer(), rincon.aGuardado())

    private companion object {
        const val CLAVE = "rincon"
    }
}

@Serializable
internal data class RinconGuardado(val quitados: Set<String>, val ropa: Set<String>)

internal fun RinconGuardado.aRincon() = Rincon(quitados, ropa.map(Prenda::valueOf).toSet())
internal fun Rincon.aGuardado() = RinconGuardado(quitados, ropa.map { it.name }.toSet())
