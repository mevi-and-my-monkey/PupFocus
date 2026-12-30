package com.mevi.pupfocus.escena

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.mevi.pupfocus.dominio.escena.Pose
import com.mevi.pupfocus.ramon.Capa
import com.mevi.pupfocus.ramon.LocalAtuendo
import com.mevi.pupfocus.tema.Tema

/** Ramón y sus cosas, con su ropa. Mide lo mismo que el diseño, por la escala. En pausa no se queda con los ojos cerrados. */
@Composable
internal fun RamonEnPose(
    pose: Pose,
    segundos: State<Float>,
    enPausa: Boolean,
    escala: Float,
    modifier: Modifier = Modifier,
) {
    val atuendo = LocalAtuendo.current
    val capas = remember(pose, atuendo, enPausa) { capasDe(pose, atuendo, conParpados = !enPausa) }
    Box(modifier.requiredSize(ANCHO_DEL_DISENO.dp * escala, ALTO_DEL_DISENO.dp * escala)) {
        capas.forEach { capa ->
            Box(Modifier.fillMaxSize().enGrupo(capa.grupo, segundos, escala)) {
                Capa(
                    capa.imagen,
                    Modifier.enSuMarco(capa.marco, escala).seMueve(capa, segundos, escala),
                    tinte = if (capa.delColorDelTexto) ColorFilter.tint(Tema.colores.texto) else null,
                )
            }
        }
    }
}

private fun Modifier.enSuMarco(marco: Marco, escala: Float) = this
    .offset(marco.x.dp * escala, marco.y.dp * escala)
    .size(marco.ancho.dp * escala, marco.alto.dp * escala)
    .graphicsLayer {
        transformOrigin = TransformOrigin(marco.ejeX, marco.ejeY)
        rotationZ = marco.giro
        scaleX = if (marco.volteado) -marco.escala else marco.escala
        scaleY = marco.escala
    }

private fun Modifier.seMueve(capa: CapaDeEscena, segundos: State<Float>, escala: Float): Modifier {
    val movimiento = capa.movimiento ?: return this
    return graphicsLayer {
        transformOrigin = TransformOrigin(capa.marco.ejeX, capa.marco.ejeY)
        aplicar(movimiento, segundos.value, escala)
    }
}

private fun Modifier.enGrupo(grupo: EnGrupo?, segundos: State<Float>, escala: Float): Modifier {
    if (grupo == null) return this
    return graphicsLayer {
        transformOrigin = TransformOrigin(grupo.ejeX / ANCHO_DEL_DISENO, grupo.ejeY / ALTO_DEL_DISENO)
        aplicar(grupo.movimiento, segundos.value, escala)
    }
}

private fun GraphicsLayerScope.aplicar(movimiento: Movimiento, segundos: Float, escala: Float) {
    movimiento.giro?.let { rotationZ = it.en(segundos) }
    movimiento.ancho?.let { scaleX = it.en(segundos) }
    movimiento.alto?.let { scaleY = it.en(segundos) }
    movimiento.x?.let { translationX = it.en(segundos) * escala * density }
    movimiento.y?.let { translationY = it.en(segundos) * escala * density }
    movimiento.opacidad?.let { alpha = it.en(segundos) }
}
