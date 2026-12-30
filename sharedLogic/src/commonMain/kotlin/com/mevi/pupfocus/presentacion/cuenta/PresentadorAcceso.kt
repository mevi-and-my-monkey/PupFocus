package com.mevi.pupfocus.presentacion.cuenta

import com.mevi.pupfocus.casosdeuso.AccesoALaCuenta
import com.mevi.pupfocus.dominio.cuenta.ACCESOS
import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.dominio.cuenta.DatoPorCorregir
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.MINIMO_DE_CONTRASENA
import com.mevi.pupfocus.dominio.cuenta.esCorreo
import com.mevi.pupfocus.dominio.cuenta.revisarAlta
import com.mevi.pupfocus.dominio.cuenta.revisarEntrada

/** Crear cuenta o Iniciar sesión. Son la misma pantalla con distintos campos. */
enum class ModoDeAcceso { CREAR, ENTRAR }

data class EstadoAcceso(
    val modo: ModoDeAcceso,
    val titulo: String,
    val explicacion: String,
    val boton: String,
    val oCon: String,
    val accesos: List<OpcionDeAcceso>,
    val preguntaDeCambio: String,
    val botonDeCambio: String,
    val ayudaDeContrasena: String,
    /** Mientras responde el servicio no se puede tocar nada. */
    val esperando: Boolean,
    val problema: ProblemaDeAcceso?,
    /** Lo que se dice después de mandar el correo para cambiar la contraseña. */
    val aviso: AvisoDeCorreo?,
)

data class OpcionDeAcceso(val acceso: Acceso, val nombre: String)

enum class CampoDeAcceso { CORREO, CONTRASENA, REPETIDA }

/** Sin campo, el problema es de todo el formulario. */
data class ProblemaDeAcceso(val campo: CampoDeAcceso?, val texto: String)

data class AvisoDeCorreo(val titulo: String, val texto: String)

/** El correo y la contraseña llegan como dato y aquí no se guardan. alTerminar dice si ya entró. */
class PresentadorAcceso(private val acceso: AccesoALaCuenta) {
    private var modo = ModoDeAcceso.CREAR
    private var esperando = false
    private var problema: ProblemaDeAcceso? = null
    private var aviso: AvisoDeCorreo? = null

    fun estado(): EstadoAcceso {
        val creando = modo == ModoDeAcceso.CREAR
        return EstadoAcceso(
            modo = modo,
            titulo = if (creando) "Crea tu cuenta" else "¡Qué bueno verte!",
            explicacion = if (creando) "Para no perder tu racha ni su casa." else "Ramón te guardó el lugar.",
            boton = if (creando) "Crear mi cuenta" else "Iniciar sesión",
            oCon = if (creando) "o créala con" else "o entra con",
            accesos = ACCESOS.map { OpcionDeAcceso(it, it.nombre()) },
            preguntaDeCambio = if (creando) "¿Ya tienes cuenta?" else "¿No tienes cuenta?",
            botonDeCambio = if (creando) "Iniciar sesión" else "Crear cuenta",
            ayudaDeContrasena = if (creando) "Mínimo $MINIMO_DE_CONTRASENA caracteres" else "",
            esperando = esperando,
            problema = problema,
            aviso = aviso,
        )
    }

    /** Se llama al abrir la pantalla y al pasar de una a la otra. */
    fun abrir(modo: ModoDeAcceso) {
        this.modo = modo
        limpiar()
    }

    fun cambiarDeModo() = abrir(if (modo == ModoDeAcceso.CREAR) ModoDeAcceso.ENTRAR else ModoDeAcceso.CREAR)

    fun cerrarAviso() {
        aviso = null
    }

    /** El botón principal. repetida solo se usa al crear la cuenta. */
    fun mandar(correo: String, contrasena: String, repetida: String, ahora: Long, alTerminar: (Boolean) -> Unit) {
        val creando = modo == ModoDeAcceso.CREAR
        val falta = if (creando) revisarAlta(correo, contrasena, repetida) else revisarEntrada(correo, contrasena)
        if (falta != null) {
            limpiar()
            problema = falta.problema()
            return alTerminar(false)
        }
        pedir(alTerminar) { alResponder ->
            if (creando) {
                acceso.crear(correo, contrasena, ahora, alResponder)
            } else {
                acceso.entrar(correo, contrasena, ahora, alResponder)
            }
        }
    }

    fun entrarCon(opcion: Acceso, ahora: Long, alTerminar: (Boolean) -> Unit) =
        pedir(alTerminar) { alResponder -> acceso.entrarCon(opcion, ahora, alResponder) }

    /** No dice si el correo tiene cuenta, para no contárselo a cualquiera. */
    fun recuperarContrasena(correo: String, alTerminar: () -> Unit) {
        if (!esCorreo(correo)) {
            limpiar()
            problema = ProblemaDeAcceso(CampoDeAcceso.CORREO, "Escribe tu correo para mandarte el enlace.")
            return alTerminar()
        }
        pedir({ alTerminar() }) { alResponder ->
            acceso.recuperarContrasena(correo) { falla ->
                if (falla == null) {
                    aviso = AvisoDeCorreo(
                        titulo = "Te mandamos un correo",
                        texto = "Si hay una cuenta con ${correo.trim()}, ahí viene el enlace para cambiar tu contraseña.",
                    )
                }
                alResponder(falla)
            }
        }
    }

    private fun pedir(alTerminar: (Boolean) -> Unit, accion: ((Falla?) -> Unit) -> Unit) {
        if (esperando) return
        limpiar()
        esperando = true
        accion { falla ->
            esperando = false
            problema = falla?.problema()
            alTerminar(falla == null)
        }
    }

    private fun limpiar() {
        problema = null
        aviso = null
    }
}

private fun Acceso.nombre(): String = when (this) {
    Acceso.GOOGLE -> "Continuar con Google"
    Acceso.APPLE -> "Continuar con Apple"
}

private fun DatoPorCorregir.problema(): ProblemaDeAcceso = when (this) {
    DatoPorCorregir.CORREO -> ProblemaDeAcceso(CampoDeAcceso.CORREO, "Revisa tu correo. Parece incompleto.")
    DatoPorCorregir.CONTRASENA_VACIA -> ProblemaDeAcceso(CampoDeAcceso.CONTRASENA, "Escribe tu contraseña.")
    DatoPorCorregir.CONTRASENA_CORTA ->
        ProblemaDeAcceso(CampoDeAcceso.CONTRASENA, "Tu contraseña necesita mínimo $MINIMO_DE_CONTRASENA caracteres.")
    DatoPorCorregir.CONTRASENAS_DISTINTAS ->
        ProblemaDeAcceso(CampoDeAcceso.REPETIDA, "Las contraseñas no coinciden. Revisa la segunda.")
}

private fun Falla.problema(): ProblemaDeAcceso? = when (this) {
    Falla.CANCELADO -> null
    Falla.CORREO_OCUPADO -> ProblemaDeAcceso(CampoDeAcceso.CORREO, "Ya hay una cuenta con ese correo. Inicia sesión.")
    Falla.DATOS_INCORRECTOS -> ProblemaDeAcceso(null, "El correo o la contraseña no son correctos.")
    Falla.CONTRASENA_DEBIL -> ProblemaDeAcceso(CampoDeAcceso.CONTRASENA, "Esa contraseña es fácil de adivinar. Prueba otra.")
    Falla.MUCHOS_INTENTOS -> ProblemaDeAcceso(null, "Fueron muchos intentos. Espera un poco y prueba otra vez.")
    Falla.SIN_INTERNET -> ProblemaDeAcceso(null, "Sin internet. Prueba otra vez cuando vuelva la conexión.")
    Falla.SIN_CUENTA_DE_GOOGLE -> ProblemaDeAcceso(
        campo = null,
        texto = "No hay una cuenta de Google en este teléfono. Agrégala en sus ajustes o usa tu correo.",
    )
    Falla.ENTRAR_DE_NUEVO, Falla.OTRA -> ProblemaDeAcceso(null, "Algo salió mal. Prueba otra vez.")
}
