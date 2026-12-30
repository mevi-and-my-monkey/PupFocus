package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.premios.RepositorioDeRacha
import kotlinx.serialization.Serializable

class RachaEnAlmacen(private val almacen: Almacen) : RepositorioDeRacha {
    override fun leer(): Racha =
        almacen.leerJson(CLAVE, RachaGuardada.serializer()) { Racha(it.dias, it.ultimoDia, it.mejor ?: it.dias) } ?: Racha(0, 0)

    override fun guardar(racha: Racha) =
        almacen.guardarJson(CLAVE, RachaGuardada.serializer(), RachaGuardada(racha.dias, racha.ultimoDia, racha.mejor))

    private companion object {
        const val CLAVE = "racha"
    }
}

@Serializable
private data class RachaGuardada(val dias: Int, val ultimoDia: Long, val mejor: Int? = null)
