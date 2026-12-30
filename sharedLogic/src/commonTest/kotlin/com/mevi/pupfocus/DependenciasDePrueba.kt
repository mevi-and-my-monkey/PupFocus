package com.mevi.pupfocus

import com.mevi.pupfocus.casosdeuso.BloqueoDePrueba
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.Almacen
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.datos.NubeDeMuestra
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos
import com.mevi.pupfocus.dominio.bloqueo.PantallaDeBloqueo

fun dependenciasDePrueba(
    almacen: Almacen = AlmacenEnMemoria(),
    programador: ProgramadorDeAvisos = ProgramadorDePrueba(),
    bloqueo: PantallaDeBloqueo = BloqueoDePrueba(),
    nube: NubeDeMuestra = NubeDeMuestra(),
) = Dependencias(almacen, programador, bloqueo, cuentas = nube, nube = nube)
