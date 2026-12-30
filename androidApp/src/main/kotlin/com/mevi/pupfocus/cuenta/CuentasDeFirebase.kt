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

class CuentasDeFirebase(private val google: VentanaDeGoogle) : ServicioDeCuentas {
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
        Acceso.APPLE -> alTerminar(Falla.OTRA)
    }

    override fun mandarCorreoDeContrasena(correo: String, alTerminar: (Falla?) -> Unit) {
        firebase.sendPasswordResetEmail(correo).addOnCompleteListener {
            alTerminar(it.exception?.takeIf { error -> error !is FirebaseAuthInvalidUserException }?.falla())
        }
    }

    override fun cerrar() {
        firebase.signOut()
        google.olvidar()
    }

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

private fun Exception.fallaDeLaSesion(): Falla =
    if (this is FirebaseAuthInvalidUserException) Falla.ENTRAR_DE_NUEVO else falla()

private fun Exception.falla(): Falla = when (this) {
    is FirebaseNetworkException -> Falla.SIN_INTERNET
    is FirebaseTooManyRequestsException -> Falla.MUCHOS_INTENTOS
    is FirebaseAuthUserCollisionException -> Falla.CORREO_OCUPADO
    is FirebaseAuthWeakPasswordException -> Falla.CONTRASENA_DEBIL
    is FirebaseAuthRecentLoginRequiredException -> Falla.ENTRAR_DE_NUEVO
    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> Falla.DATOS_INCORRECTOS
    else -> Falla.OTRA
}
