package com.mevi.pupfocus.escena

import org.jetbrains.compose.resources.DrawableResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.allDrawableResources

/** El diseño mide 320 de ancho, y los botones empiezan a los 528 de alto. */
internal const val ANCHO_DEL_DISENO = 320f
internal const val ALTO_DEL_DISENO = 640f
internal const val DONDE_EMPIEZA_EL_PANEL = 528f

/** Dónde va una imagen en el diseño. El eje va de 0 a 1 dentro de la imagen: desde ahí gira y crece. */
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

/** Mueve varias capas juntas, desde un punto del diseño. */
internal class EnGrupo(val ejeX: Float, val ejeY: Float, val movimiento: Movimiento)

/** delColorDelTexto es para las imágenes blancas que se pintan según sea día o noche. */
internal class CapaDeEscena(
    nombre: String,
    val marco: Marco,
    val movimiento: Movimiento? = null,
    val grupo: EnGrupo? = null,
    val delColorDelTexto: Boolean = false,
) {
    val imagen: DrawableResource = Res.allDrawableResources.getValue(nombre)
}
