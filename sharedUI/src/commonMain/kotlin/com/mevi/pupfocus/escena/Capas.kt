package com.mevi.pupfocus.escena

import org.jetbrains.compose.resources.DrawableResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.allDrawableResources

internal const val ANCHO_DEL_DISENO = 320f
internal const val ALTO_DEL_DISENO = 640f
internal const val DONDE_EMPIEZA_EL_PANEL = 528f

internal data class Marco(
    val x: Float,
    val y: Float,
    val ancho: Float,
    val alto: Float,
    val ejeX: Float = 0.5f,
    val ejeY: Float = 0.5f,
    val giro: Float = 0f,
    val escala: Float = 1f,
    val volteado: Boolean = false,
) {
    fun alTamano(tamano: Float, x: Float, y: Float) = copy(
        x = x + this.x * tamano,
        y = y + this.y * tamano,
        ancho = ancho * tamano,
        alto = alto * tamano,
    )
}

internal class Movimiento(
    val giro: Pista? = null,
    val ancho: Pista? = null,
    val alto: Pista? = null,
    val x: Pista? = null,
    val y: Pista? = null,
    val opacidad: Pista? = null,
)

internal class EnGrupo(val ejeX: Float, val ejeY: Float, val movimiento: Movimiento)

internal class CapaDeEscena(
    nombre: String,
    val marco: Marco,
    val movimiento: Movimiento? = null,
    val grupo: EnGrupo? = null,
    val delColorDelTexto: Boolean = false,
) {
    val imagen: DrawableResource = Res.allDrawableResources.getValue(nombre)
}
