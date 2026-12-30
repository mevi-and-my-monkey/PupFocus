package com.mevi.pupfocus.inicio

import androidx.compose.runtime.Composable

/** Escribe la hora con el formato de 12 o 24 horas del teléfono. */
@Composable
expect fun horaLocal(milisegundos: Long): String
