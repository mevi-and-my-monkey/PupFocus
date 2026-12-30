package com.mevi.pupfocus.cuenta

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreException.Code
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestoreSettings
import com.mevi.pupfocus.datos.Nube
import com.mevi.pupfocus.dominio.cuenta.Falla

/**
 * La copia en Firestore: cuentas/{id}/partes/{clave}, con un solo campo de texto.
 * Siempre habla con el servidor y no guarda nada aparte: lo del teléfono ya está en su almacén.
 * Se escribe con transacciones porque sin internet fallan; lo demás se quedaría esperando sin avisar.
 */
class NubeDeFirestore : Nube {
    private val firestore = FirebaseFirestore.getInstance().apply {
        firestoreSettings = firestoreSettings { setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()) }
    }

    override fun leer(cuenta: String, alLeer: (Map<String, String>, Falla?) -> Unit) {
        partes(cuenta).get(Source.SERVER).addOnCompleteListener { tarea ->
            val partes = if (tarea.isSuccessful) tarea.result.documents else emptyList()
            val textos = partes.associate { it.id to it.getString(TEXTO).orEmpty() }
            alLeer(textos, tarea.exception?.falla())
        }
    }

    override fun guardar(cuenta: String, textos: Map<String, String>, alTerminar: (Falla?) -> Unit) {
        firestore.runTransaction { cambios ->
            textos.forEach { (clave, texto) -> cambios.set(partes(cuenta).document(clave), mapOf(TEXTO to texto)) }
        }.addOnCompleteListener { alTerminar(it.exception?.falla()) }
    }

    override fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit) {
        partes(cuenta).get(Source.SERVER).onSuccessTask { todas ->
            firestore.runTransaction { cambios -> todas.forEach { cambios.delete(it.reference) } }
        }.addOnCompleteListener { alTerminar(it.exception?.falla()) }
    }

    private fun partes(cuenta: String): CollectionReference =
        firestore.collection("cuentas").document(cuenta).collection("partes")

    private companion object {
        const val TEXTO = "texto"
    }
}

private fun Exception.falla(): Falla = when ((this as? FirebaseFirestoreException)?.code) {
    Code.UNAVAILABLE, Code.DEADLINE_EXCEEDED -> Falla.SIN_INTERNET
    else -> Falla.OTRA
}
