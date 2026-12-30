package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.RepositorioDeCiclo
import com.mevi.pupfocus.dominio.ciclo.Tramo
import kotlinx.serialization.Serializable

class CicloEnAlmacen(private val almacen: Almacen) : RepositorioDeCiclo {
    override fun leer(): Ciclo? = almacen.leerJson(CLAVE, CicloGuardado.serializer(), CicloGuardado::aCiclo)

    override fun guardar(ciclo: Ciclo?) {
        if (ciclo == null) {
            almacen.guardar(CLAVE, null)
        } else {
            almacen.guardarJson(CLAVE, CicloGuardado.serializer(), ciclo.aGuardado())
        }
    }

    private companion object {
        const val CLAVE = "ciclo"
    }
}

@Serializable
private data class CicloGuardado(
    val actividad: String,
    val sesiones: Int,
    val pausadoEn: Long? = null,
    val pausaHasta: Long? = null,
    val vistoHasta: Long? = null,
    val empezo: Long? = null,
    val plan: List<TramoGuardado>,
)

@Serializable
private data class TramoGuardado(val fase: String, val sesion: Int, val inicio: Long, val fin: Long)

/** Un ciclo guardado por una versión anterior puede no traer vistoHasta ni empezo: se cuentan desde su inicio. */
private fun CicloGuardado.aCiclo(): Ciclo {
    val ciclo = Ciclo(
        plan = plan.map { Tramo(Fase.valueOf(it.fase), it.sesion, it.inicio, it.fin) },
        sesiones = sesiones,
        actividad = Actividad.valueOf(actividad),
        pausadoEn = pausadoEn,
        pausaHasta = pausaHasta,
    )
    return ciclo.copy(vistoHasta = vistoHasta ?: ciclo.vistoHasta, empezo = empezo ?: ciclo.empezo)
}

private fun Ciclo.aGuardado() = CicloGuardado(
    actividad = actividad.name,
    sesiones = sesiones,
    pausadoEn = pausadoEn,
    pausaHasta = pausaHasta,
    vistoHasta = vistoHasta,
    empezo = empezo,
    plan = plan.map { TramoGuardado(it.fase.name, it.sesion, it.inicio, it.fin) },
)
