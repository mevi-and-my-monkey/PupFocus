package com.mevi.pupfocus.cuenta

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialManagerCallback
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.mevi.pupfocus.R
import com.mevi.pupfocus.dominio.cuenta.Falla

/** La ventana del teléfono para elegir una cuenta de Google. Se abre sobre la pantalla que está a la vista. */
class VentanaDeGoogle(private val contexto: Context, private val pantalla: () -> Activity?) {
    private val credenciales = CredentialManager.create(contexto)
    private val hiloDeLaPantalla = ContextCompat.getMainExecutor(contexto)

    /** Da el permiso que Firebase cambia por una sesión, o por qué no se pudo. */
    fun pedir(alTerminar: (String?, Falla?) -> Unit) {
        val actividad = pantalla() ?: return alTerminar(null, Falla.OTRA)
        // El plugin de Google saca este número de google-services.json.
        val opcion = GetSignInWithGoogleOption.Builder(contexto.getString(R.string.default_web_client_id)).build()
        credenciales.getCredentialAsync(
            context = actividad,
            request = GetCredentialRequest(listOf(opcion)),
            cancellationSignal = null,
            executor = hiloDeLaPantalla,
            callback = object : CredentialManagerCallback<GetCredentialResponse, GetCredentialException> {
                override fun onResult(result: GetCredentialResponse) {
                    val permiso = result.permiso()
                    alTerminar(permiso, if (permiso == null) Falla.OTRA else null)
                }

                override fun onError(e: GetCredentialException) {
                    // En la tienda casi siempre es la huella que falta en Firebase: ver diseno/PUBLICAR.md.
                    if (e !is GetCredentialCancellationException) Log.w("PupFocus", "Google no dejó entrar: ${e.type}", e)
                    alTerminar(null, e.falla())
                }
            },
        )
    }

    /** Para que la próxima vez vuelva a preguntar con qué cuenta. */
    fun olvidar() = credenciales.clearCredentialStateAsync(
        request = ClearCredentialStateRequest(),
        cancellationSignal = null,
        executor = hiloDeLaPantalla,
        callback = object : CredentialManagerCallback<Void?, ClearCredentialException> {
            override fun onResult(result: Void?) = Unit
            override fun onError(e: ClearCredentialException) = Unit
        },
    )

    private fun GetCredentialException.falla(): Falla = when (this) {
        is GetCredentialCancellationException -> Falla.CANCELADO
        is NoCredentialException -> Falla.SIN_CUENTA_DE_GOOGLE
        else -> Falla.OTRA
    }

    private fun GetCredentialResponse.permiso(): String? = (credential as? CustomCredential)
        ?.takeIf { it.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL }
        ?.let { runCatching { GoogleIdTokenCredential.createFrom(it.data).idToken }.getOrNull() }
}
