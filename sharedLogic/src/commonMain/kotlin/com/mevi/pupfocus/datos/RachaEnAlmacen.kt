package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.premios.RepositorioDeRacha
import kotlinx.serialization.Serializable

class RachaEnAlmacen(private val almacen: Almacen) : RepositorioDeRacha {
    override fun leer(): Racha = almacen.leerJson(CLAVE, RachaGuardada.serializer(), RachaGuardada::aRacha) ?: Racha(0, 0)

    override fun guardar(racha: Racha) = almacen.guardarJson(CLAVE, RachaGuardada.serializer(), racha.aGuardada())

    private companion object {
        const val CLAVE = "racha"
    }
}

@Serializable
internal data class RachaGuardada(val dias: Int, val ultimoDia: Long, val mejor: Int? = null)

internal fun RachaGuardada.aRacha() = Racha(dias, ultimoDia, mejor ?: dias)
internal fun Racha.aGuardada() = RachaGuardada(dias, ultimoDia, mejor)
