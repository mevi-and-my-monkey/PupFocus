package com.mevi.pupfocus

import com.mevi.pupfocus.casosdeuso.AccesoALaCuenta
import com.mevi.pupfocus.casosdeuso.ArregloDelRincon
import com.mevi.pupfocus.casosdeuso.AvanceDelTelefono
import com.mevi.pupfocus.casosdeuso.BorradoDeLaCuenta
import com.mevi.pupfocus.casosdeuso.CambioDeAjustes
import com.mevi.pupfocus.casosdeuso.ControlDelCiclo
import com.mevi.pupfocus.casosdeuso.CopiaDelAvance
import com.mevi.pupfocus.casosdeuso.EleccionDeEscena
import com.mevi.pupfocus.casosdeuso.PrimerEncuentro
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.datos.AjustesEnAlmacen
import com.mevi.pupfocus.datos.Almacen
import com.mevi.pupfocus.datos.CalendarioDelTelefono
import com.mevi.pupfocus.datos.CicloEnAlmacen
import com.mevi.pupfocus.datos.CopiaEnPartes
import com.mevi.pupfocus.datos.CopiaHechaEnAlmacen
import com.mevi.pupfocus.datos.Nube
import com.mevi.pupfocus.datos.PerfilEnAlmacen
import com.mevi.pupfocus.datos.RachaEnAlmacen
import com.mevi.pupfocus.datos.RinconEnAlmacen
import com.mevi.pupfocus.datos.SesionesEnAlmacen
import com.mevi.pupfocus.datos.TurnoEnAlmacen
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos
import com.mevi.pupfocus.dominio.bloqueo.PantallaDeBloqueo
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas
import com.mevi.pupfocus.presentacion.ajustes.PresentadorAjustes
import com.mevi.pupfocus.presentacion.cuenta.PresentadorAcceso
import com.mevi.pupfocus.presentacion.cuenta.PresentadorCuenta
import com.mevi.pupfocus.presentacion.inicio.PresentadorInicio
import com.mevi.pupfocus.presentacion.pasos.PresentadorPasos
import com.mevi.pupfocus.presentacion.progreso.PresentadorHistorial
import com.mevi.pupfocus.presentacion.progreso.PresentadorProgreso
import com.mevi.pupfocus.presentacion.rincon.PresentadorRincon
import com.mevi.pupfocus.presentacion.rincon.PresentadorRopa

/** Aquí se arma todo. Cada app crea una sola, con lo que es propio de su teléfono. */
class Dependencias(
    almacen: Almacen,
    programador: ProgramadorDeAvisos,
    bloqueo: PantallaDeBloqueo,
    cuentas: ServicioDeCuentas,
    nube: Nube,
) {
    private val repositorioDeAjustes = AjustesEnAlmacen(almacen)
    private val ciclos = CicloEnAlmacen(almacen)
    private val calendario = CalendarioDelTelefono()
    private val sesiones = SesionesEnAlmacen(almacen)
    private val rachas = RachaEnAlmacen(almacen)
    private val rincones = RinconEnAlmacen(almacen)
    private val perfiles = PerfilEnAlmacen(almacen)
    private val registro = RegistroDeSesiones(ciclos, sesiones, rachas, calendario)
    private val arreglo = ArregloDelRincon(rincones, registro)
    private val escenas = EleccionDeEscena(TurnoEnAlmacen(almacen), arreglo)

    val control = ControlDelCiclo(ciclos, repositorioDeAjustes, registro, programador, bloqueo)
    private val cambio = CambioDeAjustes(repositorioDeAjustes, control)
    private val encuentro = PrimerEncuentro(perfiles)

    private val telefono = AvanceDelTelefono(sesiones, rachas, rincones, repositorioDeAjustes, perfiles)
    private val enLaNube = CopiaEnPartes(nube)
    private val copia = CopiaDelAvance(
        cuentas, enLaNube, CopiaHechaEnAlmacen(almacen), telefono, encuentro, control, calendario,
    )
    private val entrada = AccesoALaCuenta(cuentas, copia, encuentro)
    private val borrado = BorradoDeLaCuenta(cuentas, enLaNube, copia, telefono, control, escenas)

    val pasos = PresentadorPasos(encuentro)
    val inicio = PresentadorInicio(control, registro, cambio, encuentro, escenas)
    val rincon = PresentadorRincon(arreglo, registro)
    val ropa = PresentadorRopa(arreglo)
    val progreso = PresentadorProgreso(registro, calendario)
    val historial = PresentadorHistorial(registro, calendario)
    val ajustes = PresentadorAjustes(cambio)
    val acceso = PresentadorAcceso(entrada)
    val cuenta = PresentadorCuenta(entrada, copia, borrado, registro, encuentro, calendario)
}
