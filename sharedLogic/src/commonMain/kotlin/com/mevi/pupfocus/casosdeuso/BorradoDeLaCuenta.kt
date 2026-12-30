package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.copia.CopiaEnLaNube
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

/**
 * Borra la copia, la cuenta y lo del teléfono, en ese orden. Si algo falla se detiene ahí:
 * lo del teléfono sigue completo y la copia se vuelve a hacer sola.
 */
class BorradoDeLaCuenta(
    private val cuentas: ServicioDeCuentas,
    private val nube: CopiaEnLaNube,
    private val copia: CopiaDelAvance,
    private val telefono: AvanceDelTelefono,
    private val control: ControlDelCiclo,
    private val escenas: EleccionDeEscena,
) {
    fun borrar(ahora: Long, alTerminar: (Falla?) -> Unit) {
        val cuenta = cuentas.actual() ?: return alTerminar(null)
        val terminar = { falla: Falla? ->
            copia.reanudar()
            alTerminar(falla)
        }
        copia.detener {
            nube.borrar(cuenta.id) { sinBorrar ->
                if (sinBorrar != null) {
                    terminar(sinBorrar)
                } else {
                    cuentas.borrar { falla ->
                        if (falla == null) borrarElTelefono(ahora)
                        terminar(falla)
                    }
                }
            }
        }
    }

    private fun borrarElTelefono(ahora: Long) {
        copia.olvidar()
        control.olvidar(ahora)
        escenas.olvidar()
        telefono.borrar()
    }
}
