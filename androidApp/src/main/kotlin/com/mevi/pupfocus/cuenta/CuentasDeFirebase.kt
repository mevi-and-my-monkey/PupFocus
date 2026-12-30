package com.mevi.pupfocus.cuenta

import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.dominio.cuenta.Cuenta
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.dominio.cuenta.ServicioDeCuentas

/** Las cuentas en Firebase. Sus tareas avisan en el hilo de la pantalla y recuerdan la sesión sin internet. */
class CuentasDeFirebase(private val google: VentanaDeGoogle) : ServicioDeCuentas {
    // En español, como toda la app: así llega el correo para cambiar la contraseña.
    private val firebase = FirebaseAuth.getInstance().apply { setLanguageCode("es") }

    override fun actual(): Cuenta? = firebase.currentUser?.let {
        Cuenta(id = it.uid, correo = it.email.orEmpty(), nombre = it.displayName.orEmpty())
    }

    override fun crear(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit) =
        firebase.createUserWithEmailAndPassword(correo, contrasena).avisar(alTerminar)

    override fun entrar(correo: String, contrasena: String, alTerminar: (Falla?) -> Unit) =
        firebase.signInWithEmailAndPassword(correo, contrasena).avisar(alTerminar)

    override fun entrarCon(acceso: Acceso, alTerminar: (Falla?) -> Unit) = when (acceso) {
        Acceso.GOOGLE -> google.pedir { permiso, falla ->
            if (permiso == null) {
                alTerminar(falla)
            } else {
                firebase.signInWithCredential(GoogleAuthProvider.getCredential(permiso, null)).avisar(alTerminar)
            }
        }
        // Está oculto: ver ACCESOS, en Cuenta.kt.
        Acceso.APPLE -> alTerminar(Falla.OTRA)
    }

    /** Si el correo no tiene cuenta tampoco se dice, para no contárselo a cualquiera. */
    override fun mandarCorreoDeContrasena(correo: String, alTerminar: (Falla?) -> Unit) {
        firebase.sendPasswordResetEmail(correo).addOnCompleteListener {
            alTerminar(it.exception?.takeIf { error -> error !is FirebaseAuthInvalidUserException }?.falla())
        }
    }

    override fun cerrar() {
        firebase.signOut()
        google.olvidar()
    }

    /** Al leer otra vez la cuenta, Firebase dice si la sesión ya no vale. Las dos horas son de su servidor. */
    override fun revisarSesion(alTerminar: (Falla?, Long) -> Unit) {
        val persona = firebase.currentUser ?: return alTerminar(Falla.ENTRAR_DE_NUEVO, 0)
        persona.reload().onSuccessTask { persona.getIdToken(true) }.addOnCompleteListener {
            val permiso = if (it.isSuccessful) it.result else null
            val segundos = permiso?.run { issuedAtTimestamp - authTimestamp } ?: 0
            alTerminar(it.exception?.fallaDeLaSesion(), segundos * 1000)
        }
    }

    override fun borrar(alTerminar: (Falla?) -> Unit) {
        val persona = firebase.currentUser ?: return alTerminar(null)
        persona.delete().addOnCompleteListener {
            val falla = it.exception?.fallaDeLaSesion()
            if (falla == null) google.olvidar()
            alTerminar(falla)
        }
    }
}

private fun Task<*>.avisar(alTerminar: (Falla?) -> Unit) {
    addOnCompleteListener { alTerminar(it.exception?.falla()) }
}

/** La sesión puede dejar de valer: por ejemplo, si cambió su contraseña en otro teléfono. */
private fun Exception.fallaDeLaSesion(): Falla =
    if (this is FirebaseAuthInvalidUserException) Falla.ENTRAR_DE_NUEVO else falla()

/** La contraseña débil va antes: Firebase la cuenta también como dato incorrecto. */
private fun Exception.falla(): Falla = when (this) {
    is FirebaseNetworkException -> Falla.SIN_INTERNET
    is FirebaseTooManyRequestsException -> Falla.MUCHOS_INTENTOS
    is FirebaseAuthUserCollisionException -> Falla.CORREO_OCUPADO
    is FirebaseAuthWeakPasswordException -> Falla.CONTRASENA_DEBIL
    is FirebaseAuthRecentLoginRequiredException -> Falla.ENTRAR_DE_NUEVO
    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> Falla.DATOS_INCORRECTOS
    else -> Falla.OTRA
}
