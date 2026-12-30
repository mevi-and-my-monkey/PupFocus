package com.mevi.pupfocus.dominio.bloqueo

import com.mevi.pupfocus.dominio.ciclo.Ciclo

/** El tiempo del ciclo fuera de la app. Cada teléfono lo muestra a su manera. */
interface PantallaDeBloqueo {
    /** Sin ciclo, se quita. */
    fun mostrar(ciclo: Ciclo?, ahora: Long)
}

/** Lo que se puede tocar sin abrir la app. */
enum class AccionDeBloqueo { PAUSAR, CONTINUAR, SALTAR_DESCANSO, OTRO_CICLO, TERMINAR }
