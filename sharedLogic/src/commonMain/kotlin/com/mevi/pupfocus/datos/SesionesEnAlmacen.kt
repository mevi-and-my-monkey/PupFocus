package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.sesiones.RepositorioDeSesiones
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

class SesionesEnAlmacen(private val almacen: Almacen) : RepositorioDeSesiones {
    /** La pantalla las consulta cada segundo y pueden ser muchas: se leen del teléfono una sola vez. */
    private var leidas: List<SesionHecha>? = null

    override fun leer(): List<SesionHecha> = leidas
        ?: almacen.leerJson(CLAVE, FORMATO) { guardadas -> guardadas.map(SesionGuardada::aSesion) }
            .orEmpty()
            .also { leidas = it }

    override fun guardar(sesiones: List<SesionHecha>) {
        almacen.guardarJson(CLAVE, FORMATO, sesiones.map(SesionHecha::aGuardada))
        leidas = sesiones
    }

    private companion object {
        const val CLAVE = "sesiones"
        val FORMATO = ListSerializer(SesionGuardada.serializer())
    }
}

@Serializable
internal data class SesionGuardada(
    val id: String,
    val actividad: String,
    val inicio: Long,
    val fin: Long,
    val minutos: Int,
    val cuenta: Boolean? = null,
    val cierraCiclo: Boolean = false,
)

internal fun SesionGuardada.aSesion() =
    SesionHecha(id, Actividad.valueOf(actividad), inicio, fin, minutos, cuenta, cierraCiclo)

internal fun SesionHecha.aGuardada() =
    SesionGuardada(id, actividad.name, inicio, fin, minutos, cuenta, cierraCiclo)
