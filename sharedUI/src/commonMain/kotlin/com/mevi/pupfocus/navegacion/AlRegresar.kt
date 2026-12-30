package com.mevi.pupfocus.navegacion

import androidx.compose.runtime.Composable

/** Qué hace el botón o gesto de regresar del teléfono mientras esta pantalla está a la vista. */
@Composable
expect fun AlRegresar(accion: () -> Unit)
