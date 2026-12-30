package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.dominio.cuenta.Cuenta
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

/**
 * Cuentas y copia de mentira, solo en la memoria, para las pruebas.
 */
class NubeDeMuestra : ServicioDeCuentas, Nube {
    /** Si no es null, lo siguiente que se pida falla así. */
    var falla: Falla? = null

    var desdeQueEntro = 0L

    /** Como falla, pero al revisar la sesión. ENTRAR_DE_NUEVO también la cierra, como en Android. */
    var fallaDeLaSesion: Falla? = null

    /** Como falla, pero solo al borrar la cuenta. */
    var fallaAlBorrarLaCuenta: Falla? = null
    val textos = mutableMapOf<String, Map<String, String>>()

    private val contrasenas = mutableMapOf<String, String>()
    private var abierta: Cuenta? = null

    override fun actual(): Cuenta? = abierta

    override fun crear(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit) {
        val problema = falla ?: Falla.CORREO_OCUPADO.takeIf { correo in contrasenas }
        if (problema == null) {
            contrasenas[correo] = contrasena
            abrir(correo)
        }
        alTerminar(problema)
    }

    override fun entrar(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit) {
        val problema = falla ?: Falla.DATOS_INCORRECTOS.takeIf { contrasenas[correo] != contrasena }
        if (problema == null) abrir(correo)
        alTerminar(problema)
    }

    override fun entrarCon(acceso: Acceso, alTerminar: (Falla?) -> Unit) {
        if (falla == null) abrir("sam@correo.com", "Sam")
        alTerminar(falla)
    }

    override fun mandarCorreoDeContrasena(correo: String, alTerminar: (Falla?) -> Unit) = alTerminar(falla)

    override fun cerrar() {
        abierta = null
    }

    override fun revisarSesion(alTerminar: (Falla?, Long) -> Unit) {
        if (fallaDeLaSesion == Falla.ENTRAR_DE_NUEVO) abierta = null
        alTerminar(falla ?: fallaDeLaSesion, desdeQueEntro)
    }

    override fun borrar(alTerminar: (Falla?) -> Unit) {
        val problema = falla ?: fallaAlBorrarLaCuenta
        if (problema == null) {
            abierta?.let { contrasenas -= it.correo }
            abierta = null
        }
        alTerminar(problema)
    }

    override fun leer(cuenta: String, alLeer: (Map<String, String>, Falla?) -> Unit) =
        alLeer(textos[cuenta].orEmpty(), falla)

    override fun guardar(cuenta: String, textos: Map<String, String>, alTerminar: (Falla?) -> Unit) {
        if (falla == null) this.textos[cuenta] = this.textos[cuenta].orEmpty() + textos
        alTerminar(falla)
    }

    override fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit) {
        if (falla == null) textos -= cuenta
        alTerminar(falla)
    }

    private fun abrir(correo: String, nombre: String = "") {
        abierta = Cuenta(id = correo, correo, nombre)
    }
}
