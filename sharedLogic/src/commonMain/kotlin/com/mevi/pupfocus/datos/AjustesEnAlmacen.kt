package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import kotlinx.serialization.Serializable

class AjustesEnAlmacen(private val almacen: Almacen) : RepositorioDeAjustes {
    override fun leer(): Ajustes =
        almacen.leerJson(CLAVE, AjustesGuardados.serializer(), AjustesGuardados::aAjustes) ?: Ajustes()

    override fun guardar(ajustes: Ajustes) =
        almacen.guardarJson(CLAVE, AjustesGuardados.serializer(), ajustes.aGuardados())

    private companion object {
        const val CLAVE = "ajustes"
    }
}

@Serializable
internal data class AjustesGuardados(
    val foco: Int,
    val corto: Int,
    val largo: Int,
    val ciclo: Int,
    val avisos: Boolean? = null,
    val automatico: Boolean = true,
    val ladridos: Boolean = true,
    val modoNoche: Boolean? = null,
)

internal fun AjustesGuardados.aAjustes() =
    Ajustes(foco, corto, largo, ciclo, avisos, automatico, ladridos, modoNoche)

internal fun Ajustes.aGuardados() =
    AjustesGuardados(foco, corto, largo, ciclo, avisos, automatico, ladridos, modoNoche)
