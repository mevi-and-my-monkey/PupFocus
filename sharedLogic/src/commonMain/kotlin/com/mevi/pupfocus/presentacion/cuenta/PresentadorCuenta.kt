package com.mevi.pupfocus.presentacion.cuenta

import com.mevi.pupfocus.casosdeuso.AccesoALaCuenta
import com.mevi.pupfocus.casosdeuso.BorradoDeLaCuenta
import com.mevi.pupfocus.casosdeuso.CopiaDelAvance
import com.mevi.pupfocus.casosdeuso.PrimerEncuentro
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.dominio.calendario.Calendario
import com.mevi.pupfocus.dominio.cuenta.Cuenta
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.premios.Prenda
import com.mevi.pupfocus.dominio.premios.ganados
import com.mevi.pupfocus.dominio.progreso.minutosDeLaSemana
import com.mevi.pupfocus.presentacion.texto.contar
import com.mevi.pupfocus.presentacion.texto.duracionDe
import com.mevi.pupfocus.presentacion.texto.nombreDelDia

sealed interface EstadoCuenta

data class SinCuenta(val texto: String) : EstadoCuenta

/** nombre es el correo si la persona no dijo el suyo; entonces correo queda vacío. */
data class ConCuenta(
    val nombre: String,
    val correo: String,
    val copia: EstadoDeLaCopia,
    val datos: List<DatoDeLaCuenta>,
    val borrando: Boolean,
    /** Por qué no se pudo borrar la cuenta. */
    val problema: String?,
) : EstadoCuenta

/** momento va después de detalle; cada teléfono lo escribe con su formato de 12 o 24 horas. */
data class EstadoDeLaCopia(
    val titulo: String,
    val detalle: String,
    val momento: Long? = null,
    val guardada: Boolean = false,
    val puedeReintentar: Boolean = false,
    /** Entonces solo se ofrece intentar de nuevo: salir y borrar necesitan conexión. */
    val sinInternet: Boolean = false,
)

/** hablado es para los lectores de pantalla. */
data class DatoDeLaCuenta(val nombre: String, val valor: String, val hablado: String = valor)

class PresentadorCuenta(
    private val acceso: AccesoALaCuenta,
    private val copia: CopiaDelAvance,
    private val borrado: BorradoDeLaCuenta,
    private val registro: RegistroDeSesiones,
    private val encuentro: PrimerEncuentro,
    private val calendario: Calendario,
) {
    private var borrando = false
    private var problema: String? = null

    /** El servicio cerró la sesión al querer borrar: la cuenta sigue ahí y hay que decirlo. */
    private var quedoSinBorrar = false

    fun estado(ahora: Long): EstadoCuenta {
        val cuenta = acceso.cuenta() ?: return SinCuenta(if (quedoSinBorrar) SIN_BORRAR else SOLO_EN_EL_TELEFONO)
        val nombre = encuentro.nombre()
        return ConCuenta(
            nombre = nombre.ifEmpty { cuenta.correo },
            correo = if (nombre.isEmpty()) "" else cuenta.correo,
            copia = estadoDeLaCopia(cuenta, calendario.diaDe(ahora)),
            datos = datos(ahora),
            borrando = borrando,
            problema = problema,
        )
    }

    /** Se llama al abrir la app, al anotar una sesión, al ver la cuenta y con "Intentar de nuevo". */
    fun guardarCopia(ahora: Long, alTerminar: () -> Unit) = copia.guardar(ahora, alTerminar)

    fun cerrarSesion() {
        problema = null
        quedoSinBorrar = false
        acceso.cerrar()
    }

    /** Ya con la confirmación de la persona. */
    fun borrar(ahora: Long, alTerminar: () -> Unit) {
        if (borrando) return
        borrando = true
        problema = null
        quedoSinBorrar = false
        borrado.borrar(ahora) { falla ->
            borrando = false
            quedoSinBorrar = falla != null && acceso.cuenta() == null
            problema = falla?.takeUnless { quedoSinBorrar }?.alBorrar()
            alTerminar()
        }
    }

    private fun estadoDeLaCopia(cuenta: Cuenta, hoy: Long): EstadoDeLaCopia {
        val ultima = copia.ultima(cuenta)
        val falla = copia.falla
        return when {
            falla == Falla.SIN_INTERNET -> EstadoDeLaCopia(
                titulo = "Sin internet",
                detalle = "Puedes seguir usando la app. Tu avance se sube solo cuando vuelva la conexión.",
                puedeReintentar = true,
                sinInternet = true,
            )
            falla != null -> EstadoDeLaCopia(
                titulo = "No se pudo guardar",
                detalle = "Tu avance sigue en este teléfono.",
                puedeReintentar = true,
            )
            ultima == null -> EstadoDeLaCopia("Guardando tu avance", "Puedes seguir usando la app.")
            else -> EstadoDeLaCopia(
                titulo = "Todo está guardado",
                detalle = "Última copia: ${cuando(calendario.diaDe(ultima), hoy)}",
                momento = ultima,
                guardada = true,
            )
        }
    }

    private fun cuando(dia: Long, hoy: Long): String = when (hoy - dia) {
        0L -> "hoy"
        1L -> "ayer"
        else -> nombreDelDia(dia, hoy).lowercase()
    }

    private fun datos(ahora: Long): List<DatoDeLaCuenta> {
        val semana = minutosDeLaSemana(registro.hechas(), calendario.diaDe(ahora), calendario).sum()
        val objetos = ganados(registro.contadas()).size
        val ropa = Prenda.entries.count { it.ganada(registro.mejorRacha()) }
        return listOf(
            DatoDeLaCuenta("Racha", contar(registro.diasDeRacha(ahora).toLong(), "día")),
            DatoDeLaCuenta("Esta semana", duracionDe(semana)),
            DatoDeLaCuenta("Su rincón", contar(objetos.toLong(), "objeto")),
            DatoDeLaCuenta("Para Ramón", "$ropa / ${Prenda.entries.size}", "$ropa de ${Prenda.entries.size}"),
        )
    }
}

private const val SOLO_EN_EL_TELEFONO = "Tu avance vive solo en este teléfono."
private const val SIN_BORRAR = "Tu sesión se cerró y tu cuenta no se borró. Inicia sesión otra vez para borrarla."

private fun Falla.alBorrar(): String = when (this) {
    Falla.SIN_INTERNET -> "Para borrar tu cuenta necesitas internet."
    Falla.ENTRAR_DE_NUEVO -> "Por seguridad, cierra sesión, vuelve a entrar y borra tu cuenta."
    else -> "No se pudo borrar tu cuenta. Prueba otra vez."
}
