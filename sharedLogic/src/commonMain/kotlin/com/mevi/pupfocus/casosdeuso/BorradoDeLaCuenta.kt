package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.copia.CopiaEnLaNube
import com.mevi.pupfocus.dominio.cuenta.ENTRADA_RECIENTE_MS
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

/**
 * Revisa la sesión y borra la copia, la cuenta y lo del teléfono, en ese orden. Si algo falla se detiene ahí:
 * lo del teléfono sigue completo y, si la copia ya se había borrado, se vuelve a subir.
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
            cuentas.revisarSesion { sinSesion, desdeQueEntro ->
                when {
                    sinSesion != null -> terminar(sinSesion)
                    desdeQueEntro > ENTRADA_RECIENTE_MS -> terminar(Falla.ENTRAR_DE_NUEVO)
                    else -> nube.borrar(cuenta.id) { sinBorrar ->
                        if (sinBorrar != null) terminar(sinBorrar) else borrarLaCuenta(ahora, terminar)
                    }
                }
            }
        }
    }

    private fun borrarLaCuenta(ahora: Long, terminar: (Falla?) -> Unit) = cuentas.borrar { falla ->
        if (falla == null) {
            borrarElTelefono(ahora)
            terminar(null)
        } else {
            copia.reanudar()
            copia.guardar(ahora) { terminar(falla) }
        }
    }

    private fun borrarElTelefono(ahora: Long) {
        copia.olvidar()
        control.olvidar(ahora)
        escenas.olvidar()
        telefono.borrar()
    }
}
