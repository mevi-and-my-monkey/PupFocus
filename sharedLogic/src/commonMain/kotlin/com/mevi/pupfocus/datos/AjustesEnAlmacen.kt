package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import kotlinx.serialization.Serializable

class AjustesEnAlmacen(private val almacen: Almacen) : RepositorioDeAjustes {
    override fun leer(): Ajustes =
        almacen.leerJson(CLAVE, AjustesGuardados.serializer()) {
            Ajustes(it.foco, it.corto, it.largo, it.ciclo, it.avisos)
        } ?: Ajustes()

    override fun guardar(ajustes: Ajustes) = almacen.guardarJson(
        CLAVE,
        AjustesGuardados.serializer(),
        AjustesGuardados(ajustes.foco, ajustes.corto, ajustes.largo, ajustes.ciclo, ajustes.avisos),
    )

    private companion object {
        const val CLAVE = "ajustes"
    }
}

@Serializable
private data class AjustesGuardados(
    val foco: Int,
    val corto: Int,
    val largo: Int,
    val ciclo: Int,
    val avisos: Boolean? = null,
)
