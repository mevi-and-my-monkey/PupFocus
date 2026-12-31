package com.mevi.pupfocus.avisos

import androidx.compose.runtime.Composable

interface PermisoDeAvisos {
    val concedido: Boolean

    fun pedir(alResponder: () -> Unit)

    fun activar(alResponder: () -> Unit)
}

@Composable
expect fun recordarPermisoDeAvisos(): PermisoDeAvisos
