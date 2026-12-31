package com.mevi.pupfocus.dominio.rincon

import com.mevi.pupfocus.dominio.premios.Prenda

data class Rincon(
    val quitados: Set<String> = emptySet(),
    val ropa: Set<Prenda> = setOf(Prenda.PALIACATE),
)

interface RepositorioDeRincon {
    fun leer(): Rincon
    fun guardar(rincon: Rincon)
}
