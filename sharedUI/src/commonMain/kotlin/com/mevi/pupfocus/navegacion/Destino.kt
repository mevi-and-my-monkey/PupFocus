package com.mevi.pupfocus.navegacion

import org.jetbrains.compose.resources.DrawableResource
import pupfocus.sharedui.generated.resources.Res
import pupfocus.sharedui.generated.resources.ic_ajustes
import pupfocus.sharedui.generated.resources.ic_inicio
import pupfocus.sharedui.generated.resources.ic_progreso
import pupfocus.sharedui.generated.resources.ic_rincon

enum class Destino(val nombre: String, val icono: DrawableResource) {
    INICIO("Inicio", Res.drawable.ic_inicio),
    RINCON("Rincón", Res.drawable.ic_rincon),
    PROGRESO("Progreso", Res.drawable.ic_progreso),
    AJUSTES("Ajustes", Res.drawable.ic_ajustes),
}
