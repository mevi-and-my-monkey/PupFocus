package com.mevi.pupfocus.datos

import java.util.TimeZone

internal actual fun desfaseLocal(momento: Long): Long = TimeZone.getDefault().getOffset(momento).toLong()
