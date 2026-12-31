package com.mevi.pupfocus.ramon

import androidx.compose.runtime.staticCompositionLocalOf
import com.mevi.pupfocus.presentacion.rincon.Atuendo

val LocalAtuendo = staticCompositionLocalOf { Atuendo(cuello = "paliacate", lentes = false, gorro = false) }
