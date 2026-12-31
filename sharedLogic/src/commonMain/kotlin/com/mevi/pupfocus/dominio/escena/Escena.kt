package com.mevi.pupfocus.dominio.escena

enum class Pose(internal val conAudifonos: Boolean = false) {
    CURIOSO,
    LEE,
    TRABAJA,
    ESTUDIA,
    MUSICA(conAudifonos = true),
    MARIPOSA,
    LEE_ECHADO,
    DE_PASEO,
    SE_ASOMA,
    MIRA_EL_CIELO,
    PANZA_ARRIBA(conAudifonos = true),
    JUEGA,
}

enum class Fondo { NUBES, HOJAS, LLUVIA, PAJARITOS, ESTRELLAS_FUGACES, LUCIERNAGAS }

data class Escena(
    val pose: Pose = Pose.CURIOSO,
    val deDia: Fondo = Fondo.NUBES,
    val deNoche: Fondo = Fondo.ESTRELLAS_FUGACES,
)
