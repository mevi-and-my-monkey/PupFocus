package com.mevi.pupfocus.avisos

import android.content.Intent
import com.mevi.pupfocus.dominio.avisos.AccionDeAviso
import com.mevi.pupfocus.dominio.avisos.Aviso
import com.mevi.pupfocus.dominio.avisos.Sonido

private const val CUANDO = "cuando"
private const val TITULO = "titulo"
private const val TEXTO = "texto"
private const val SONIDO = "sonido"
private const val ACCIONES = "acciones"

/** El aviso viaja completo en la alarma, para mostrarlo sin volver a calcular nada. */
fun Intent.conAviso(aviso: Aviso): Intent = this
    .putExtra(CUANDO, aviso.cuando)
    .putExtra(TITULO, aviso.titulo)
    .putExtra(TEXTO, aviso.texto)
    .putExtra(SONIDO, aviso.sonido.name)
    .putExtra(ACCIONES, aviso.acciones.map { it.name }.toTypedArray())

fun Intent.aviso(): Aviso? {
    return Aviso(
        cuando = getLongExtra(CUANDO, 0),
        titulo = getStringExtra(TITULO) ?: return null,
        texto = getStringExtra(TEXTO) ?: return null,
        sonido = Sonido.entries.find { it.name == getStringExtra(SONIDO) } ?: return null,
        acciones = getStringArrayExtra(ACCIONES).orEmpty().mapNotNull { accionLlamada(it) },
    )
}

fun Intent.conAccion(accion: AccionDeAviso, avisoDe: Long): Intent =
    setAction(accion.name).putExtra(CUANDO, avisoDe)

val Intent.accionDeAviso: AccionDeAviso? get() = accionLlamada(action)
val Intent.avisoDe: Long get() = getLongExtra(CUANDO, 0)

private fun accionLlamada(nombre: String?) = AccionDeAviso.entries.find { it.name == nombre }
