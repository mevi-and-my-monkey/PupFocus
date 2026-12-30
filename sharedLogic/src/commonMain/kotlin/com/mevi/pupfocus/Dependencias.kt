package com.mevi.pupfocus

import com.mevi.pupfocus.casosdeuso.ArregloDelRincon
import com.mevi.pupfocus.casosdeuso.CambioDeAjustes
import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.casosdeuso.PrimerEncuentro
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.Almacen
import com.mevi.pupfocus.datos.CalendarioDelTelefono
import com.mevi.pupfocus.datos.CicloEnAlmacen
import com.mevi.pupfocus.datos.PerfilEnAlmacen
import com.mevi.pupfocus.datos.RachaEnAlmacen
import com.mevi.pupfocus.datos.RinconEnAlmacen
import com.mevi.pupfocus.datos.SesionesEnAlmacen
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos
import com.mevi.pupfocus.dominio.bloqueo.PantallaDeBloqueo
import com.mevi.pupfocus.presentacion.ajustes.PresentadorAjustes
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio
import com.mevi.pupfocus.presentacion.pasos.PresentadorPasos
import com.mevi.pupfocus.presentacion.progreso.PresentadorHistorial
import com.mevi.pupfocus.presentacion.progreso.PresentadorProgreso
import com.mevi.pupfocus.presentacion.rincon.PresentadorRincon
import com.mevi.pupfocus.presentacion.rincon.PresentadorRopa

/** Aquí se arma todo. Cada app crea una sola, con lo que es propio de su teléfono. */
class Dependencias(almacen: Almacen, programador: ProgramadorDeAvisos, bloqueo: PantallaDeBloqueo) {
    private val repositorioDeAjustes = AjustesEnAlmacen(almacen)
    private val ciclos = CicloEnAlmacen(almacen)
    private val calendario = CalendarioDelTelefono()
    private val registro =
        RegistroDeSesiones(ciclos, SesionesEnAlmacen(almacen), RachaEnAlmacen(almacen), calendario)
    private val arreglo = ArregloDelRincon(RinconEnAlmacen(almacen), registro)

    val control = ControlDelCiclo(ciclos, repositorioDeAjustes, registro, programador, bloqueo)
    private val cambio = CambioDeAjustes(repositorioDeAjustes, control)
    private val encuentro = PrimerEncuentro(PerfilEnAlmacen(almacen))

    val pasos = PresentadorPasos(encuentro)
    val inicio = PresentadorInicio(control, registro, cambio, encuentro)
    val rincon = PresentadorRincon(arreglo, registro)
    val ropa = PresentadorRopa(arreglo)
    val progreso = PresentadorProgreso(registro, calendario)
    val historial = PresentadorHistorial(registro, calendario)
    val ajustes = PresentadorAjustes(cambio)
}
