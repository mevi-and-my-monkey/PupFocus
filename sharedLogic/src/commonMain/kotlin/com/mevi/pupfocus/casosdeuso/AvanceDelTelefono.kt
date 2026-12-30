package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import com.mevi.pupfocus.dominio.copia.Avance
import com.mevi.pupfocus.dominio.copia.Preferencias
import com.mevi.pupfocus.dominio.perfil.Perfil
import com.mevi.pupfocus.dominio.perfil.RepositorioDePerfil
import com.mevi.pupfocus.dominio.perfil.conNombre
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.premios.RepositorioDeRacha
import com.mevi.pupfocus.dominio.rincon.RepositorioDeRincon
import com.mevi.pupfocus.dominio.rincon.Rincon
import com.mevi.pupfocus.dominio.sesiones.RepositorioDeSesiones

/** Todo lo que la persona tiene guardado en este teléfono, junto. */
class AvanceDelTelefono(
    private val sesiones: RepositorioDeSesiones,
    private val rachas: RepositorioDeRacha,
    private val rincones: RepositorioDeRincon,
    private val ajustes: RepositorioDeAjustes,
    private val perfiles: RepositorioDePerfil,
) {
    fun leer() = Avance(
        preferencias = Preferencias(perfiles.leer().nombre, rincones.leer(), ajustes.leer().copy(avisos = null)),
        sesiones = sesiones.leer(),
        racha = rachas.leer(),
    )

    fun guardar(avance: Avance) {
        sesiones.guardar(avance.sesiones)
        rachas.guardar(avance.racha)
        rincones.guardar(avance.preferencias.rincon)
        ajustes.guardar(avance.preferencias.ajustes.copy(avisos = ajustes.leer().avisos))
        perfiles.guardar(perfiles.leer().conNombre(avance.preferencias.nombre))
    }

    /** La app queda como recién instalada. */
    fun borrar() {
        sesiones.guardar(emptyList())
        rachas.guardar(Racha(0, 0))
        rincones.guardar(Rincon())
        ajustes.guardar(Ajustes())
        perfiles.guardar(Perfil())
    }
}
