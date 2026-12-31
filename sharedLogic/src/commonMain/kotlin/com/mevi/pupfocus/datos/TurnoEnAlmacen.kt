package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.escena.Pose
import com.mevi.pupfocus.dominio.escena.RepositorioDeTurno
import com.mevi.pupfocus.dominio.escena.Turno
import kotlinx.serialization.Serializable

class TurnoEnAlmacen(private val almacen: Almacen) : RepositorioDeTurno {
    override fun leer(): Turno? = almacen.leerJson(CLAVE, TurnoGuardado.serializer()) {
        Turno(it.ciclo, it.sesion, it.numero, pose(it.compania), pose(it.sorpresa))
    }

    override fun guardar(turno: Turno?) {
        if (turno == null) {
            almacen.guardar(CLAVE, null)
        } else {
            val guardado = with(turno) { TurnoGuardado(ciclo, sesion, numero, compania?.name, sorpresa?.name) }
            almacen.guardarJson(CLAVE, TurnoGuardado.serializer(), guardado)
        }
    }

    private fun pose(nombre: String?): Pose? = Pose.entries.firstOrNull { it.name == nombre }

    private companion object {
        const val CLAVE = "turno"
    }
}

@Serializable
private data class TurnoGuardado(
    val ciclo: Long,
    val sesion: Int,
    val numero: Int,
    val compania: String? = null,
    val sorpresa: String? = null,
)
