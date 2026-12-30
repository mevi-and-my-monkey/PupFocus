package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.dominio.cuenta.Cuenta
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

/** Crear la cuenta, entrar y salir. Al entrar se junta el avance de una vez. */
class AccesoALaCuenta(
    private val cuentas: ServicioDeCuentas,
    private val copia: CopiaDelAvance,
    private val encuentro: PrimerEncuentro,
) {
    fun cuenta(): Cuenta? = cuentas.actual()

    fun crear(correo: String, contrasena: String, ahora: Long, alTerminar: (Falla?) -> Unit) =
        cuentas.crear(correo.trim(), contrasena, alEntrar(ahora, alTerminar))

    fun entrar(correo: String, contrasena: String, ahora: Long, alTerminar: (Falla?) -> Unit) =
        cuentas.entrar(correo.trim(), contrasena, alEntrar(ahora, alTerminar))

    fun entrarCon(acceso: Acceso, ahora: Long, alTerminar: (Falla?) -> Unit) =
        cuentas.entrarCon(acceso, alEntrar(ahora, alTerminar))

    fun recuperarContrasena(correo: String, alTerminar: (Falla?) -> Unit) =
        cuentas.mandarCorreoDeContrasena(correo.trim(), alTerminar)

    /** Lo del teléfono se queda: solo deja de copiarse. */
    fun cerrar() = cuentas.cerrar()

    /** Si la copia falla, la persona ya entró: la copia se vuelve a intentar después. */
    private fun alEntrar(ahora: Long, alTerminar: (Falla?) -> Unit): (Falla?) -> Unit = { falla ->
        if (falla != null) {
            alTerminar(falla)
        } else {
            cuentas.actual()?.let { encuentro.nombrarSiFalta(it.nombre) }
            copia.guardar(ahora) { alTerminar(null) }
        }
    }
}
