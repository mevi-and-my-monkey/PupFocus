package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.copia.CopiaHecha
import com.mevi.pupfocus.dominio.copia.RepositorioDeCopia
import kotlinx.serialization.Serializable

class CopiaHechaEnAlmacen(private val almacen: Almacen) : RepositorioDeCopia {
    override fun leer(): CopiaHecha? = almacen.leerJson(CLAVE, CopiaHechaGuardada.serializer()) {
        CopiaHecha(it.cuenta, it.momento, it.preferencias.aPreferencias())
    }

    override fun guardar(copia: CopiaHecha?) {
        if (copia == null) {
            almacen.guardar(CLAVE, null)
        } else {
            val guardada = CopiaHechaGuardada(copia.cuenta, copia.momento, copia.preferencias.aGuardadas())
            almacen.guardarJson(CLAVE, CopiaHechaGuardada.serializer(), guardada)
        }
    }

    private companion object {
        const val CLAVE = "copia"
    }
}

@Serializable
private data class CopiaHechaGuardada(val cuenta: String, val momento: Long, val preferencias: PreferenciasGuardadas)
