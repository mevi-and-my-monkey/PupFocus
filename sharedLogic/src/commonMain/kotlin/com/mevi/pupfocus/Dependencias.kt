package com.mevi.pupfocus

import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.Almacen
import com.mevi.pupfocus.datos.CicloEnAlmacen
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio

/** Aquí se arma todo. Cada app crea una sola, con el almacén de su teléfono. */
class Dependencias(almacen: Almacen) {
    private val ajustes = AjustesEnAlmacen(almacen)

    val inicio = PresentadorInicio(ControlDelCiclo(CicloEnAlmacen(almacen), ajustes), ajustes)
}
