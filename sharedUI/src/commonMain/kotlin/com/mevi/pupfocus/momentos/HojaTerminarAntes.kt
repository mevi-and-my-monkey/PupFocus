package com.mevi.pupfocus.momentos

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mevi.pupfocus.componentes.BotonDeOrilla
import com.mevi.pupfocus.componentes.BotonDeTexto
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.HojaDePregunta
import com.mevi.pupfocus.tema.Tema

/** Se abre con "Saltar" en Concentración. Tocar afuera es igual a "Seguir concentrado". */
@Composable
fun HojaTerminarAntes(explicacion: String, alSeguir: () -> Unit, alPausar: () -> Unit, alTerminar: () -> Unit) =
    HojaDePregunta("¿Terminamos antes?", explicacion, alCerrar = alSeguir) {
        BotonPrincipal("Seguir concentrado", alSeguir, fondo = Tema.colores.accion, letra = Color.White)
        BotonDeOrilla("Pausar 5 minutos", alPausar)
        BotonDeTexto("Terminar la sesión", alTerminar, color = Tema.colores.alerta)
    }
