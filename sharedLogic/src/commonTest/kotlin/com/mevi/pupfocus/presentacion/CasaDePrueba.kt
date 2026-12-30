package com.mevi.pupfocus.presentacion

import com.mevi.pupfocus.casosdeuso.ArregloDelRincon
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.datos.CicloEnAlmacen
import com.mevi.pupfocus.datos.RachaEnAlmacen
import com.mevi.pupfocus.datos.RinconEnAlmacen
import com.mevi.pupfocus.datos.SesionesEnAlmacen
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.premios.Racha
import com.mevi.pupfocus.dominio.sesiones.SesionHecha

/** Sesiones y racha ya guardadas, para probar los presentadores. Los días cambian a la medianoche universal. */
class CasaDePrueba(sesiones: List<SesionHecha> = emptyList(), racha: Racha = Racha(0, 0)) {
    private val almacen = AlmacenEnMemoria()
    val calendario = Calendario { it.floorDiv(DIA_MS) }
    val registro = RegistroDeSesiones(
        CicloEnAlmacen(almacen),
        SesionesEnAlmacen(almacen).also { it.guardar(sesiones) },
        RachaEnAlmacen(almacen).also { it.guardar(racha) },
        calendario,
    )
    val arreglo = ArregloDelRincon(RinconEnAlmacen(almacen), registro)
}

/** Una sesión que empieza en ese minuto del día. */
fun sesion(
    dia: Long,
    minuto: Int,
    actividad: Actividad = Actividad.ESTUDIAR,
    minutos: Int = 25,
    cuenta: Boolean? = true,
    cierraCiclo: Boolean = false,
): SesionHecha {
    val inicio = dia * DIA_MS + minuto * MINUTO_MS
    return SesionHecha("$inicio", actividad, inicio, inicio + minutos * MINUTO_MS, minutos, cuenta, cierraCiclo)
}

fun muchas(cantidad: Int) = List(cantidad) { sesion(dia = 1, minuto = it * 30) }

fun mediodia(dia: Long) = dia * DIA_MS + DIA_MS / 2

private const val DIA_MS = 86_400_000L
