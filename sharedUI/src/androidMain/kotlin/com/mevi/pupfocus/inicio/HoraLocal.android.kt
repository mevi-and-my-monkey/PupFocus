package com.mevi.pupfocus.inicio

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.util.Date

@Composable
actual fun horaLocal(milisegundos: Long): String =
    DateFormat.getTimeFormat(LocalContext.current).format(Date(milisegundos))
