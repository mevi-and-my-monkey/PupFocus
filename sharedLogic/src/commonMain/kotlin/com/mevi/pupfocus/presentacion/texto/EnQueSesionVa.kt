package com.mevi.pupfocus.presentacion.texto

import com.mevi.pupfocus.dominio.ciclo.Ciclo
import com.mevi.pupfocus.dominio.ciclo.Fase
import com.mevi.pupfocus.dominio.ciclo.Tramo
import com.mevi.pupfocus.dominio.ciclo.enPausa

internal fun enQueSesionVa(ciclo: Ciclo, tramo: Tramo): String =
    "Sesión ${tramo.sesion} de ${ciclo.sesiones}" + if (ciclo.enPausa) ", en pausa" else ""

internal fun loQueTermino(ciclo: Ciclo, tramo: Tramo): String =
    if (tramo.sesion == ciclo.sesiones) {
        "Terminaste las ${ciclo.sesiones} sesiones"
    } else {
        "Terminaste la sesión ${tramo.sesion} de ${ciclo.sesiones}"
    }

internal fun loQueSigue(ciclo: Ciclo, tramo: Tramo): String =
    "Sigue la sesión ${tramo.sesion + 1} de ${ciclo.sesiones}"

internal fun descansoQueCorre(fase: Fase, faltanMs: Long): Tiempo = tiempoDe(faltanMs).let {
    val descanso = if (fase == Fase.LARGO) "Tu descanso largo" else "Tu descanso"
    Tiempo(texto = "$descanso ya empezó: ${it.texto}", hablado = "$descanso ya empezó. ${it.hablado}")
}

internal fun sigueSolaEn(faltanMs: Long): Tiempo = tiempoDe(faltanMs).let {
    Tiempo(texto = "Sigue sola en ${it.texto}", hablado = "Sigue sola. ${it.hablado}")
}
