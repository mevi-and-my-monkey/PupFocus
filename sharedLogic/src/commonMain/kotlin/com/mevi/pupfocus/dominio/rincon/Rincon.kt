package com.mevi.pupfocus.dominio.rincon

import com.mevi.pupfocus.dominio.premios.Prenda

/** Se guarda lo que se quitó y no lo que está puesto: así cada objeto nuevo aparece solo en su lugar. */
data class Rincon(
    val quitados: Set<String> = emptySet(),
    val ropa: Set<Prenda> = setOf(Prenda.PALIACATE),
)

interface RepositorioDeRincon {
    fun leer(): Rincon
    fun guardar(rincon: Rincon)
}
