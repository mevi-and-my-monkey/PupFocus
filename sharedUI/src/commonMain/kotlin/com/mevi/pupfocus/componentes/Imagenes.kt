package com.mevi.pupfocus.componentes

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.allDrawableResources

@Composable
fun imagen(grupo: String, id: String): Painter =
    painterResource(Res.allDrawableResources.getValue("${grupo}_$id"))
