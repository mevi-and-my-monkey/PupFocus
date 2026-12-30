package com.mevi.pupfocus.dominio.cuenta

/** nombre queda vacío si el servicio no lo sabe; Google sí lo da. */
data class Cuenta(val id: String, val correo: String, val nombre: String = "")

/** Las cuentas de otros con las que se puede entrar. */
enum class Acceso { GOOGLE, APPLE }

/** Las que se ofrecen hoy en las dos apps. Apple espera a que exista la cuenta de desarrollador: aquí se prende. */
val ACCESOS: List<Acceso> = listOf(Acceso.GOOGLE)

/** Firebase pide haber entrado en los últimos 5 minutos para borrar la cuenta. Aquí se deja un minuto de margen. */
const val ENTRADA_RECIENTE_MS = 4 * 60_000L

/** Por qué no se pudo hacer algo con la cuenta o con la copia. */
enum class Falla {
    SIN_INTERNET,
    CORREO_OCUPADO,
    DATOS_INCORRECTOS,
    CONTRASENA_DEBIL,
    MUCHOS_INTENTOS,

    /** Para borrar la cuenta hay que haber entrado hace poco. */
    ENTRAR_DE_NUEVO,

    /** La persona cerró la ventana de Google o de Apple. */
    CANCELADO,

    /** En Android se entra con las cuentas de Google que ya están en el teléfono. */
    SIN_CUENTA_DE_GOOGLE,
    OTRA,
}

/**
 * Quien guarda las cuentas. Recibe la contraseña y la app nunca la guarda.
 * Cada acción avisa al terminar, en el hilo de la pantalla: null si salió bien.
 */
interface ServicioDeCuentas {
    /** La que tiene la sesión iniciada, también sin internet. */
    fun actual(): Cuenta?

    fun crear(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit)
    fun entrar(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit)
    fun entrarCon(acceso: Acceso, alTerminar: (Falla?) -> Unit)
    fun mandarCorreoDeContrasena(correo: String, alTerminar: (Falla?) -> Unit)
    fun cerrar()

    /** Pregunta al servicio si la sesión todavía vale y hace cuántos milisegundos entró la persona. */
    fun revisarSesion(alTerminar: (Falla?, Long) -> Unit)
    fun borrar(alTerminar: (Falla?) -> Unit)
}
