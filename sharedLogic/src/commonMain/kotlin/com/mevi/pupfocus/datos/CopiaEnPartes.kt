package com.mevi.pupfocus.datos

import com.mevi.pupfocus.dominio.calendario.fechaDe
import com.mevi.pupfocus.dominio.copia.Avance
import com.mevi.pupfocus.dominio.copia.CopiaEnLaNube
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.sesiones.SesionHecha
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

/**
 * Las sesiones van en una parte por mes: así la copia puede crecer por años
 * y cada vez solo se sube lo que cambió.
 */
class CopiaEnPartes(private val nube: Nube) : CopiaEnLaNube {
    /** Lo que la cuenta ya tiene, para no volver a subirlo. */
    private var enLaNube: Pair<String, Map<String, String>>? = null

    override fun leer(cuenta: String, alTerminar: (Avance?, Falla?) -> Unit) = nube.leer(cuenta) { partes, falla ->
        val avance = if (falla == null) avanceDe(partes) else null
        when {
            falla != null -> alTerminar(null, falla)
            // Si no se entiende, no se toca: puede ser de una versión más nueva de la app.
            avance == null && partes.isNotEmpty() -> alTerminar(null, Falla.OTRA)
            else -> {
                enLaNube = cuenta to partes
                alTerminar(avance, null)
            }
        }
    }

    override fun guardar(cuenta: String, avance: Avance, alTerminar: (Falla?) -> Unit) {
        val yaEstan = enLaNube?.takeIf { it.first == cuenta }?.second.orEmpty()
        val partes = partesDe(avance)
        val cambios = partes.filter { (clave, texto) -> yaEstan[clave] != texto }
        if (cambios.isEmpty()) return alTerminar(null)
        nube.guardar(cuenta, cambios) { falla ->
            enLaNube = if (falla == null) cuenta to yaEstan + partes else null
            alTerminar(falla)
        }
    }

    override fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit) {
        enLaNube = null
        nube.borrar(cuenta, alTerminar)
    }

    private fun partesDe(avance: Avance): Map<String, String> {
        val general = GeneralGuardado(avance.preferencias.aGuardadas(), avance.racha.aGuardada())
        return avance.sesiones.groupBy(::mesDe).mapValues { (_, delMes) ->
            aJson(SESIONES, delMes.sortedBy { it.inicio }.map(SesionHecha::aGuardada))
        } + (GENERAL to aJson(GeneralGuardado.serializer(), general))
    }

    /** null si falta algo o no se entiende. */
    private fun avanceDe(partes: Map<String, String>): Avance? {
        val general = partes[GENERAL] ?: return null
        val sesiones = (partes - GENERAL).values.map { texto ->
            desdeJson(texto, SESIONES) { delMes -> delMes.map(SesionGuardada::aSesion) } ?: return null
        }
        return desdeJson(general, GeneralGuardado.serializer()) {
            Avance(it.preferencias.aPreferencias(), sesiones.flatten().sortedBy(SesionHecha::fin), it.racha.aRacha())
        }
    }

    /** El mes universal, para que no cambie al viajar. */
    private fun mesDe(sesion: SesionHecha): String {
        val fecha = fechaDe(sesion.inicio.floorDiv(DIA_MS))
        return "sesiones-${fecha.anio}-${fecha.mes.toString().padStart(2, '0')}"
    }

    private companion object {
        const val GENERAL = "general"
        const val DIA_MS = 86_400_000L
        val SESIONES = ListSerializer(SesionGuardada.serializer())
    }
}

@Serializable
private data class GeneralGuardado(val preferencias: PreferenciasGuardadas, val racha: RachaGuardada)
