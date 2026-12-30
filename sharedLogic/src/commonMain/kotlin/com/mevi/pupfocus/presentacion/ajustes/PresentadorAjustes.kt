package com.mevi.pupfocus.presentacion.ajustes

import com.mevi.pupfocus.casosdeuso.CambioDeAjustes
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.ajustes.Medida
import com.mevi.pupfocus.dominio.ajustes.esDeNoche
import com.mevi.pupfocus.dominio.ajustes.puedeRestar
import com.mevi.pupfocus.dominio.ajustes.puedeSumar
import com.mevi.pupfocus.dominio.ajustes.valorDe
import com.mevi.pupfocus.presentacion.texto.contar

data class EstadoAjustes(
    val medidas: List<MedidaAjustable>,
    val empiezaSolo: Boolean,
    val ladridos: Boolean,
    val avisos: Boolean,
    val modoNoche: Boolean,
    /** Mientras no se cambie el modo noche, la app se ve como el teléfono. */
    val sigueAlTelefono: Boolean,
)

/** hablado es para los lectores de pantalla. */
data class MedidaAjustable(
    val medida: Medida,
    val nombre: String,
    val texto: String,
    val hablado: String,
    val puedeRestar: Boolean,
    val puedeSumar: Boolean,
)

class PresentadorAjustes(private val cambio: CambioDeAjustes) {
    /** Los avisos se ven prendidos solo si el teléfono también los permite. */
    fun estado(avisosPermitidos: Boolean, telefonoDeNoche: Boolean): EstadoAjustes {
        val ajustes = cambio.leer()
        return EstadoAjustes(
            medidas = Medida.entries.map { ajustes.ajustable(it) },
            empiezaSolo = ajustes.automatico,
            ladridos = ajustes.ladridos,
            avisos = ajustes.avisos == true && avisosPermitidos,
            modoNoche = ajustes.esDeNoche(telefonoDeNoche),
            sigueAlTelefono = ajustes.modoNoche == null,
        )
    }

    fun sumar(medida: Medida) = cambio.sumar(medida)
    fun restar(medida: Medida) = cambio.restar(medida)
    fun empezarSolo(prendido: Boolean) = cambio.empezarSolo(prendido)
    fun ladrar(prendido: Boolean, ahora: Long) = cambio.ladrar(prendido, ahora)
    fun avisar(prendido: Boolean, ahora: Long) = cambio.avisar(prendido, ahora)
    fun ponerModoNoche(prendido: Boolean, telefonoDeNoche: Boolean) = cambio.ponerModoNoche(prendido, telefonoDeNoche)

    private fun Ajustes.ajustable(medida: Medida): MedidaAjustable {
        val valor = valorDe(medida)
        val sonSesiones = medida == Medida.SESIONES
        return MedidaAjustable(
            medida = medida,
            nombre = medida.nombre(),
            texto = if (sonSesiones) "$valor" else "$valor min",
            hablado = if (sonSesiones) "$valor" else contar(valor.toLong(), "minuto"),
            puedeRestar = puedeRestar(medida),
            puedeSumar = puedeSumar(medida),
        )
    }
}

private fun Medida.nombre(): String = when (this) {
    Medida.FOCO -> "Concentración"
    Medida.CORTO -> "Descanso corto"
    Medida.LARGO -> "Descanso largo"
    Medida.SESIONES -> "Sesiones por ciclo"
}
