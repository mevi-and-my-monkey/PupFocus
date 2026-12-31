package com.mevi.pupfocus.dominio.bloqueo

import com.mevi.pupfocus.dominio.ciclo.Ciclo

interface PantallaDeBloqueo {
    fun mostrar(ciclo: Ciclo?, ahora: Long)
}

enum class AccionDeBloqueo { PAUSAR, CONTINUAR, SALTAR_DESCANSO, OTRO_CICLO, TERMINAR }
