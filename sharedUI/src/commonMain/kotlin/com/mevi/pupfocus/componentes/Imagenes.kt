package com.mevi.pupfocus.componentes

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.allDrawableResources

/** Las imágenes se llaman como su grupo y su id: "mini_tapete", "retrato_gorro". */
@Composable
fun imagen(grupo: String, id: String): Painter =
    painterResource(Res.allDrawableResources.getValue("${grupo}_$id"))
