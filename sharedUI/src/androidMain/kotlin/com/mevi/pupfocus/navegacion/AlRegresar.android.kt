package com.mevi.pupfocus.navegacion

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun AlRegresar(accion: () -> Unit) = BackHandler(onBack = accion)
