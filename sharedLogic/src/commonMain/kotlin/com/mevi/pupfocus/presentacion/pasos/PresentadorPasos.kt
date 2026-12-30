package com.mevi.pupfocus.presentacion.pasos

import com.mevi.pupfocus.casosdeuso.PrimerEncuentro
import com.mevi.pupfocus.dominio.ajustes.Ajustes
import com.mevi.pupfocus.dominio.premios.Lugar
import com.mevi.pupfocus.presentacion.rincon.Habitacion
import com.mevi.pupfocus.presentacion.rincon.objetosDe
import com.mevi.pupfocus.presentacion.texto.enLetras

enum class Paso { BIENVENIDA, RAMON, TIEMPO, CASA }

/** Lo que se ve la primera vez. Lleva el contenido de todos los pasos, para poder pasar de uno a otro. */
data class EstadoPasos(
    val paso: Paso,
    val tramos: List<SesionDeMuestra>,
    val explicacionDelTiempo: String,
    val casa: Habitacion,
    val terminados: Boolean,
    /** El que ya se sabe, por ejemplo por la cuenta de Google. */
    val nombre: String = "",
)

data class SesionDeMuestra(val foco: String, val descanso: String, val esLargo: Boolean, val hablado: String)

class PresentadorPasos(private val encuentro: PrimerEncuentro) {
    private var paso = Paso.BIENVENIDA

    fun estado() = EstadoPasos(paso, TRAMOS, EXPLICACION, CASA, terminados = encuentro.yaPaso(), encuentro.nombre())

    /** Con cuenta nueva siguen los pasos; quien ya usaba la app los da por hechos al entrar. */
    fun alEntrarConCuenta() {
        if (paso == Paso.BIENVENIDA) siguiente()
    }

    /** La app quedó como nueva. */
    fun volverAEmpezar() = irA(Paso.BIENVENIDA)

    fun siguiente() = irA(Paso.entries.getOrNull(paso.ordinal + 1) ?: paso)
    fun regresar() = irA(Paso.entries.getOrNull(paso.ordinal - 1) ?: paso)

    fun irA(paso: Paso) {
        this.paso = paso
    }

    fun saltar() = encuentro.terminar()
    fun listo(nombre: String) = encuentro.terminar(nombre)

    private companion object {
        val DE_FABRICA = Ajustes()

        val TRAMOS = List(DE_FABRICA.ciclo) { numero ->
            val esLargo = numero == DE_FABRICA.ciclo - 1
            val descanso = if (esLargo) DE_FABRICA.largo else DE_FABRICA.corto
            SesionDeMuestra(
                foco = "${DE_FABRICA.foco} min",
                descanso = "$descanso",
                esLargo = esLargo,
                hablado = "${DE_FABRICA.foco} minutos y un descanso de $descanso",
            )
        }

        val EXPLICACION = "Trabajas ${DE_FABRICA.foco} minutos y descansas ${DE_FABRICA.corto}. " +
            "Después de ${enLetras(DE_FABRICA.ciclo)} sesiones viene un descanso largo."

        /** La sala casi completa, como en el diseño. */
        val CASA = Habitacion(Lugar.SALA, detras = objetosDe(Lugar.SALA).map { it.id } - "librero")
    }
}
