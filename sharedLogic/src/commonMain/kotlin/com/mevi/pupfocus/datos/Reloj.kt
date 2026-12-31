package com.mevi.pupfocus.datos

import kotlin.time.Clock

fun horaDelTelefono(): Long = Clock.System.now().toEpochMilliseconds()
