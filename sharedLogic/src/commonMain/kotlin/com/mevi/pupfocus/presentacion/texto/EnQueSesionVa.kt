package com.mevi.pupfocus.presentacion.texto

import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.enPausa

/** "Sesión 2 de 4" o "Sesión 2 de 4, en pausa". Se lee igual en la app y en la pantalla de bloqueo. */
internal fun enQueSesionVa(ciclo: Ciclo, tramo: Tramo): String =
    "Sesión ${tramo.sesion} de ${ciclo.sesiones}" + if (ciclo.enPausa) ", en pausa" else ""

/** Lo que falta para que una pausa corta termine sola. */
internal fun sigueSolaEn(faltanMs: Long): Tiempo = tiempoDe(faltanMs).let {
    Tiempo(texto = "Sigue sola en ${it.texto}", hablado = "Sigue sola. ${it.hablado}")
}
