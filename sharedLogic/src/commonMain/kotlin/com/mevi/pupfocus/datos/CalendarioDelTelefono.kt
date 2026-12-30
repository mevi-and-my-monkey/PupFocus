package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.calendario.Calendario

class CalendarioDelTelefono : Calendario {
    override fun diaDe(momento: Long): Long = (momento + desfaseLocal(momento)).floorDiv(DIA_MS)

    private companion object {
        const val DIA_MS = 86_400_000L
    }
}

/** Milisegundos entre la hora local y la universal en ese momento, con horario de verano. */
internal expect fun desfaseLocal(momento: Long): Long
