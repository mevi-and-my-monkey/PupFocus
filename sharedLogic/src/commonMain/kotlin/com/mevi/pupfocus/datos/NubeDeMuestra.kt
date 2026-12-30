package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.dominio.cuenta.Cuenta
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

/**
 * Cuentas y copia de mentira, solo en la memoria, para probar las pantallas antes de conectar Firebase.
 * Todo se olvida al cerrar la app. Con el correo sinred@correo.com, la copia falla como si no hubiera internet.
 * Se borra al llegar el servicio de verdad.
 */
class NubeDeMuestra : ServicioDeCuentas, Nube {
    /** Si no es null, lo siguiente que se pida falla así. */
    var falla: Falla? = null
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

    override fun borrar(alTerminar: (Falla?) -> Unit) {
        if (falla == null) {
            abierta?.let { contrasenas -= it.correo }
            abierta = null
        }
        alTerminar(falla)
    }

    override fun leer(cuenta: String, alTerminar: (Map<String, String>, Falla?) -> Unit) =
        alTerminar(textos[cuenta].orEmpty(), falla ?: Falla.SIN_INTERNET.takeIf { cuenta == SIN_RED })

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

    private companion object {
        const val SIN_RED = "sinred@correo.com"
    }
}
