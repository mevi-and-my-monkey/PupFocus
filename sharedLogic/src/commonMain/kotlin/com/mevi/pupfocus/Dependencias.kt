package com.mevi.pupfocus

import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.Almacen
import com.mevi.pupfocus.datos.CalendarioDelTelefono
import com.mevi.pupfocus.datos.CicloEnAlmacen
import com.mevi.pupfocus.datos.RachaEnAlmacen
import com.mevi.pupfocus.datos.SesionesEnAlmacen
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio

/** Aquí se arma todo. Cada app crea una sola, con lo que es propio de su teléfono. */
class Dependencias(almacen: Almacen, programador: ProgramadorDeAvisos) {
    private val ajustes = AjustesEnAlmacen(almacen)
    private val ciclos = CicloEnAlmacen(almacen)
    private val registro = RegistroDeSesiones(
        ciclos,
        SesionesEnAlmacen(almacen),
        RachaEnAlmacen(almacen),
        CalendarioDelTelefono(),
    )

    val control = ControlDelCiclo(ciclos, ajustes, registro, programador)
    val inicio = PresentadorInicio(control, registro, ajustes)
}
