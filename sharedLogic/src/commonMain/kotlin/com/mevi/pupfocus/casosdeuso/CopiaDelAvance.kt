package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.copia.Avance
import com.mevi.pupfocus.dominio.copia.CopiaEnLaNube
import com.mevi.pupfocus.dominio.copia.CopiaHecha
import com.mevi.pupfocus.dominio.copia.RepositorioDeCopia
import com.mevi.pupfocus.dominio.copia.juntar
import com.mevi.pupfocus.dominio.copia.paraLaNube
import com.mevi.pupfocus.dominio.cuenta.Cuenta
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

class CopiaDelAvance(
    private val cuentas: ServicioDeCuentas,
    private val nube: CopiaEnLaNube,
    private val copias: RepositorioDeCopia,
    private val telefono: AvanceDelTelefono,
    private val encuentro: PrimerEncuentro,
    private val control: ControlDelCiclo,
    private val calendario: Calendario,
) {
    var enCurso = false
        private set

    var falla: Falla? = null
        private set

    private var detenida = false
    private var alQuedarLibre: (() -> Unit)? = null

    fun ultima(cuenta: Cuenta): Long? = copiaDe(cuenta)?.momento

    fun guardar(ahora: Long, alTerminar: () -> Unit) {
        val cuenta = cuentas.actual()
        if (cuenta == null || enCurso || detenida) return alTerminar()
        enCurso = true
        nube.leer(cuenta.id) { copiado, problema ->
            if (problema != null || detenida || cuentas.actual()?.id != cuenta.id) {
                terminar(problema, alTerminar)
            } else {
                subir(cuenta, juntarConElTelefono(cuenta, copiado, ahora), ahora, alTerminar)
            }
        }
    }

    fun detener(alQuedarQuieta: () -> Unit) {
        detenida = true
        if (enCurso) alQuedarLibre = alQuedarQuieta else alQuedarQuieta()
    }

    fun reanudar() {
        detenida = false
    }

    fun olvidar() {
        copias.guardar(null)
        falla = null
    }

    private fun juntarConElTelefono(cuenta: Cuenta, copiado: Avance?, ahora: Long): Avance {
        control.ponerAlDia(ahora)
        val local = telefono.leer()
        if (copiado == null) return local
        val junto = juntar(local, copiado, copiaDe(cuenta)?.preferencias, calendario)
        telefono.guardar(junto)
        encuentro.darPorHecho()
        if (junto.preferencias.ajustes != local.preferencias.ajustes) control.reprogramarAvisos(ahora)
        return junto
    }

    private fun subir(cuenta: Cuenta, avance: Avance, ahora: Long, alTerminar: () -> Unit) =
        nube.guardar(cuenta.id, avance.paraLaNube()) { problema ->
            if (problema == null) copias.guardar(CopiaHecha(cuenta.id, ahora, avance.preferencias))
            terminar(problema, alTerminar)
        }

    private fun terminar(problema: Falla?, alTerminar: () -> Unit) {
        enCurso = false
        falla = problema
        alTerminar()
        alQuedarLibre?.also { alQuedarLibre = null }?.invoke()
    }

    private fun copiaDe(cuenta: Cuenta): CopiaHecha? = copias.leer()?.takeIf { it.cuenta == cuenta.id }
}
