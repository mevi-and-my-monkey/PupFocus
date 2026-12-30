package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.Medida
import com.mevi.pupfocus.dominio.ajustes.RepositorioDeAjustes
import com.mevi.pupfocus.dominio.ajustes.conModoNoche
import com.mevi.pupfocus.dominio.ajustes.restar
import com.mevi.pupfocus.dominio.ajustes.sumar

/**
 * Lo que la persona puede cambiar en Ajustes. Los minutos, las sesiones y el inicio automático
 * se usan desde la siguiente vez que toque "Empezar"; los avisos cambian en el momento.
 */
class CambioDeAjustes(private val ajustes: RepositorioDeAjustes, private val control: ControlDelCiclo) {
    fun leer(): Ajustes = ajustes.leer()

    fun sumar(medida: Medida) = cambiar { it.sumar(medida) }
    fun restar(medida: Medida) = cambiar { it.restar(medida) }
    fun empezarSolo(prendido: Boolean) = cambiar { it.copy(automatico = prendido) }

    fun ponerModoNoche(prendido: Boolean, telefonoDeNoche: Boolean) =
        cambiar { it.conModoNoche(prendido, telefonoDeNoche) }

    fun ladrar(prendido: Boolean, ahora: Long) = cambiarAvisos(ahora) { it.copy(ladridos = prendido) }
    fun avisar(prendido: Boolean, ahora: Long) = cambiarAvisos(ahora) { it.copy(avisos = prendido) }

    private fun cambiarAvisos(ahora: Long, cambio: (Ajustes) -> Ajustes) {
        cambiar(cambio)
        control.reprogramarAvisos(ahora)
    }

    private fun cambiar(cambio: (Ajustes) -> Ajustes) = ajustes.guardar(cambio(ajustes.leer()))
}
