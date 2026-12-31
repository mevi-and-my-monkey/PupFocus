package com.mevi.pupfocus.pasos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonDeOrilla
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.Enlace
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.ramon.EnCirculo
import com.mevi.pupfocus.ramon.RamonEnSuCirculo
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema

@Composable
fun PantallaBienvenida(alCrearCuenta: () -> Unit, alIniciarSesion: () -> Unit, alEmpezar: () -> Unit) = PantallaDePaso(
    encabezado = {
        Column {
            Titulo("PupFocus", tamano = 47.sp)
            Text(
                text = "Concéntrate con Ramón a tu lado.",
                modifier = Modifier.padding(top = 4.dp),
                color = Tema.colores.texto,
                fontFamily = Tema.letras.texto,
                fontSize = 18.sp,
                lineHeight = 25.sp,
            )
        }
    },
    escena = { RamonEnSuCirculo(EnCirculo.BIENVENIDA, it.fillMaxWidth(), crece = true) },
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BotonPrincipal("Crear cuenta", alCrearCuenta, Modifier.padding(bottom = 8.dp))
        BotonDeOrilla("Iniciar sesión", alIniciarSesion, color = Crema)
        Enlace("Empezar sin cuenta", alEmpezar, Modifier.padding(top = 4.dp), color = Crema)
    }
}

@Preview
@Composable
private fun DeDia() = PupFocusTema(deNoche = false) { PantallaBienvenida({}, {}, {}) }

@Preview
@Composable
private fun DeNoche() = PupFocusTema(deNoche = true) { PantallaBienvenida({}, {}, {}) }
