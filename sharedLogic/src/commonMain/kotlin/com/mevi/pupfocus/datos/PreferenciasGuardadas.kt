package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.copia.Preferencias
import kotlinx.serialization.Serializable

@Serializable
internal data class PreferenciasGuardadas(val nombre: String, val rincon: RinconGuardado, val ajustes: AjustesGuardados)

internal fun PreferenciasGuardadas.aPreferencias() = Preferencias(nombre, rincon.aRincon(), ajustes.aAjustes())
internal fun Preferencias.aGuardadas() = PreferenciasGuardadas(nombre, rincon.aGuardado(), ajustes.aGuardados())
