package com.mevi.pupfocus.datos

import kotlin.time.Clock

/** La hora del teléfono, en milisegundos. Las pantallas la leen aquí y la pasan como dato. */
fun horaDelTelefono(): Long = Clock.System.now().toEpochMilliseconds()
