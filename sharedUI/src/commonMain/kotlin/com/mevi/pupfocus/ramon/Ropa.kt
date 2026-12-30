package com.mevi.pupfocus.ramon

import androidx.compose.runtime.staticCompositionLocalOf
import com.mevi.pupfocus.presentacion.rincon.Atuendo

/** La ropa que Ramón lleva en toda la app. Solo se le ve sentado: en sus otras poses la imagen es fija. */
val LocalAtuendo = staticCompositionLocalOf { Atuendo(cuello = "paliacate", lentes = false, gorro = false) }
