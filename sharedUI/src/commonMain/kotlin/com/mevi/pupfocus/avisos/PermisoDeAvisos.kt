package com.mevi.pupfocus.avisos

import androidx.compose.runtime.Composable

/** El permiso del teléfono. alResponder llega siempre, con permiso o sin él. */
interface PermisoDeAvisos {
    val concedido: Boolean

    /** Abre la pregunta del teléfono. */
    fun pedir(alResponder: () -> Unit)

    /** Igual, pero si el teléfono ya no pregunta, abre sus ajustes. */
    fun activar(alResponder: () -> Unit)
}

@Composable
expect fun recordarPermisoDeAvisos(): PermisoDeAvisos
