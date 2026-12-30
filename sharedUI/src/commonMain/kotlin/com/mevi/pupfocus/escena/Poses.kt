package com.mevi.pupfocus.escena

import androidx.compose.animation.core.LinearEasing
import com.mevi.pupfocus.dominio.escena.Pose
import com.mevi.pupfocus.presentacion.rincon.Atuendo

/** Las capas de cada pose, de atrás hacia adelante. Las medidas son las de la guía, "Poses al concentrarse". */
internal fun capasDe(pose: Pose, atuendo: Atuendo, conParpados: Boolean): List<CapaDeEscena> =
    Poses(atuendo, conParpados).capas(pose)

private class Poses(private val atuendo: Atuendo, private val conParpados: Boolean) {
    fun capas(pose: Pose): List<CapaDeEscena> = when (pose) {
        Pose.CURIOSO -> sentado(Curioso)
        Pose.LEE -> sentado(Leyendo, conLentes = true) + libro()
        Pose.TRABAJA -> sentado(Trabajando) + computadora()
        Pose.ESTUDIA -> sentado(Estudiando) + taza()
        Pose.MUSICA -> sentado(AlRitmo, conAudifonos = true) + notas(34f to 250f, 288f to 215f, 20f to 200f)
        Pose.MARIPOSA -> sentado(Siguiendo) + mariposa()
        Pose.LEE_ECHADO -> echado()
        Pose.DE_PASEO -> dePaseo()
        Pose.SE_ASOMA -> seAsoma()
        Pose.MIRA_EL_CIELO -> miraElCielo()
        Pose.PANZA_ARRIBA -> panzaArriba()
        Pose.JUEGA -> juega()
    }

    private fun sentado(gesto: Pista, conLentes: Boolean = false, conAudifonos: Boolean = false): List<CapaDeEscena> {
        val marco = marcoDeCabeza(x = 146f, y = 355f)
        val respira = respira(157f, 531f)
        return listOf(
            CapaDeEscena("ramon_cola_sentado", marco.copy(ejeX = 0.69f, ejeY = 0.766f), Cola, respira),
            CapaDeEscena("ramon_ropa_torso", marco, grupo = respira),
        ) + cabeza(marco, gesto, respira, conLentes, conAudifonos)
    }

    private fun echado() = listOf(
        cola(70f, 502f, escala = 0.62f, giro = 8f),
        sombra(),
        CapaDeEscena("pose_echado_cuerpo", Marco(20f, 385f, 240f, 155f), grupo = respira(160f, 528f)),
        CapaDeEscena("pose_echado_patas", Marco(100f, 485f, 200f, 55f)),
    ) + cabeza(marcoDeCabeza(166f, 428f, escala = 0.95f, giro = 2f), Leyendo, conLentes = true) +
        libro { it.alTamano(0.76f, x = 128f, y = 127f) }

    private fun dePaseo() = listOf(
        cola(66f, 386f, escala = 0.66f, giro = 6f),
        sombra(),
        pata("pose_pie_pata1", Marco(70f, 404f, 64f, 136f), desfase = 0.75f),
        pata("pose_pie_pata2", Marco(182f, 404f, 64f, 136f)),
        pata("pose_pie_pata3", Marco(44f, 398f, 64f, 142f)),
        pata("pose_pie_pata4", Marco(154f, 398f, 64f, 142f), desfase = 0.75f),
        CapaDeEscena("pose_pie_cuerpo", Marco(36f, 340f, 204f, 120f)),
    ) + cabeza(marcoDeCabeza(204f, 356f, escala = 0.8f), Curioso)

    private fun pata(nombre: String, marco: Marco, desfase: Float = 0f) = CapaDeEscena(
        nombre,
        marco.copy(ejeY = 6f / marco.alto),
        Movimiento(giro = vaiven(-9f, 9f, ida = 1.5f, desfase = desfase)),
    )

    private fun seAsoma(): List<CapaDeEscena> {
        val sube = Pista(10f, 0f to 120f, 0.14f to 0f, 0.7f to 0f, 0.84f to 34f, 1f to 120f)
        return cabeza(
            marcoDeCabeza(140f, 500f, escala = 1.12f), Curioso, EnGrupo(160f, 528f, Movimiento(y = sube)),
        ) + CapaDeEscena("pose_asomado_patas", Marco(16f, 484f, 288f, 50f))
    }

    private fun miraElCielo(): List<CapaDeEscena> {
        val mira = EnGrupo(160f, 350f, Movimiento(giro = Pista(
            11f, 0f to 0f, 0.2f to 0f, 0.38f to -7f, 0.58f to -7f, 0.74f to 6f, 0.88f to 6f, 1f to 0f,
        )))
        return listOfNotNull(
            cola(214f, 502f, escala = 0.95f, volteada = false),
            sombra(),
            CapaDeEscena("pose_espaldas_cuerpo", Marco(50f, 325f, 220f, 215f), grupo = respira(160f, 528f)),
            when (atuendo.cuello) {
                "paliacate" -> CapaDeEscena("pose_espaldas_paliacate", Marco(96f, 336f, 128f, 92f))
                "corbata" -> CapaDeEscena("pose_espaldas_corbata", Marco(96f, 336f, 128f, 60f))
                "capa" -> CapaDeEscena("pose_espaldas_capa", Marco(56f, 336f, 208f, 180f))
                else -> null
            },
            CapaDeEscena("pose_espaldas_cabeza", Marco(46f, 205f, 228f, 175f), grupo = mira),
            if (atuendo.gorro) {
                CapaDeEscena("pose_espaldas_gorro", Marco(90f, 180f, 140f, 95f), grupo = mira)
            } else {
                null
            },
        )
    }

    private fun panzaArriba(): List<CapaDeEscena> {
        fun Marco.acostado() = alTamano(0.88f, x = 16f, y = 63.36f)
        fun pata(numero: Int, x: Float, y: Float, desfase: Float) = CapaDeEscena(
            "pose_panza_pata$numero",
            Marco(x, y, 100f, 108f, ejeX = 0.62f, ejeY = 86f / 108f).acostado(),
            Movimiento(giro = vaiven(-7f, 8f, ida = 2.6f, desfase = desfase)),
        )
        val cabeza = marcoDeCabeza(210f, 462f, escala = 0.82f, giro = 84f).copy(volteado = true)
        return listOf(
            CapaDeEscena("ramon_cola_sentado", marcoDeCola(48f, 512f, 0.62f, -20f, true).acostado(), Cola),
            sombra(),
            pata(1, 20f, 376f, desfase = 1.3f),
            pata(2, 110f, 370f, desfase = 0.6f),
            CapaDeEscena("pose_panza_cuerpo", Marco(20f, 426f, 214f, 114f).acostado(), grupo = respira(148f, 528f)),
            pata(3, -6f, 388f, desfase = 0f),
            pata(4, 84f, 376f, desfase = 1.9f),
        ) + cabeza(cabeza.acostado(), AlRitmo, conAudifonos = true) +
            notas(150f to 286f, 222f to 262f, 84f to 276f)
    }

    private fun juega() = listOf(
        cola(60f, 388f, escala = 0.72f, giro = 22f),
        sombra(),
        CapaDeEscena("pose_juega_cuerpo", Marco(24f, 350f, 250f, 190f)),
    ) + cabeza(marcoDeCabeza(182f, 430f, escala = 0.86f, giro = 6f), Curioso) +
        CapaDeEscena("con_pelota", Marco(266f, 490f, 40f, 40f), Movimiento(y = vaiven(0f, -34f, ida = 1.6f)))

    /** La cabeza con su ropa. La prenda del cuello queda detrás y no gira. */
    private fun cabeza(
        marco: Marco,
        gesto: Pista,
        grupo: EnGrupo? = null,
        conLentes: Boolean = false,
        conAudifonos: Boolean = false,
    ): List<CapaDeEscena> {
        fun capa(nombre: String, opacidad: Pista? = null) =
            CapaDeEscena(nombre, marco, Movimiento(giro = gesto, opacidad = opacidad), grupo)
        return listOfNotNull(
            atuendo.cuello?.let { CapaDeEscena("ramon_ropa_$it", marco, grupo = grupo) },
            capa("ramon_ropa_cabeza"),
            if (conParpados) capa("ramon_parpados", Parpadeo) else null,
            if (conLentes || atuendo.lentes) capa("ramon_ropa_lentes") else null,
            if (atuendo.gorro) capa("ramon_ropa_gorro") else null,
            if (conAudifonos) capa("ramon_ropa_audifonos") else null,
        )
    }
}

/** x, y es el cuello. */
private fun marcoDeCabeza(x: Float, y: Float, escala: Float = 1f, giro: Float = 0f) =
    Marco(x - 127f, y - 287f, 276f, 463f, ejeX = 0.46f, ejeY = 0.62f, giro = giro, escala = escala)

/** x, y es donde nace la cola. */
private fun marcoDeCola(x: Float, y: Float, escala: Float, giro: Float, volteada: Boolean) =
    Marco(x - 190f, y - 355f, 276f, 463f, ejeX = 0.69f, ejeY = 0.766f, giro = giro, escala = escala, volteado = volteada)

private fun cola(x: Float, y: Float, escala: Float, giro: Float = 0f, volteada: Boolean = true) =
    CapaDeEscena("ramon_cola_sentado", marcoDeCola(x, y, escala, giro, volteada), Cola)

private fun sombra() = CapaDeEscena("pose_sombra", Marco(0f, 518f, 320f, 18f))

private fun respira(x: Float, y: Float) =
    EnGrupo(x, y, Movimiento(ancho = vaiven(1f, 1.008f, ida = 1.9f), alto = vaiven(1f, 1.018f, ida = 1.9f)))

private fun libro(donde: (Marco) -> Marco = { it }) = listOf(
    CapaDeEscena("con_libro", donde(Marco(56f, 464f, 188f, 70f))),
    CapaDeEscena(
        "con_hoja",
        donde(Marco(146f, 460f, 92f, 66f, ejeX = 4f / 92f, ejeY = 40f / 66f)),
        Movimiento(
            ancho = Pista(8f, 0f to 1f, 0.55f to 1f, 0.75f to -1f, 1f to -1f),
            opacidad = Pista(8f, 0f to 0f, 0.14f to 1f, 0.75f to 1f, 0.76f to 0f, 1f to 0f),
        ),
    ),
)

private fun computadora() = listOf(
    CapaDeEscena(
        "con_brillo",
        Marco(88f, 414f, 128f, 72f),
        Movimiento(opacidad = Pista(4f, 0f to 0.25f, 0.4f to 0.5f, 0.55f to 0.32f, 1f to 0.25f)),
    ),
    CapaDeEscena("con_computadora", Marco(60f, 444f, 184f, 90f)),
)

private fun taza() = listOf(CapaDeEscena("con_taza", Marco(18f, 446f, 298f, 88f))) +
    listOf(0f, 1.2f, 2.4f).mapIndexed { i, desfase ->
        CapaDeEscena(
            "con_vapor",
            Marco(240f + 9f * i, 416f, 16f, 34f),
            Movimiento(
                y = Pista(3.6f, 0f to 6f, 1f to -22f, desfase = desfase),
                opacidad = Pista(3.6f, 0f to 0f, 0.35f to 0.8f, 1f to 0f, desfase = desfase),
            ),
        )
    }

/** Suben y se borran, una después de otra. */
private fun notas(vararg lugares: Pair<Float, Float>) = lugares.mapIndexed { i, (x, y) ->
    val desfase = listOf(0f, 1.8f, 3.4f)[i]
    CapaDeEscena(
        if (i == 0) "con_notas" else "con_nota",
        Marco(x - 8f, y - 6f, if (i == 0) 34f else 24f, 34f),
        Movimiento(
            giro = Pista(5.2f, 0f to -8f, 1f to 10f, desfase = desfase),
            x = Pista(5.2f, 0f to 0f, 1f to 8f, desfase = desfase),
            y = Pista(5.2f, 0f to 14f, 1f to -64f, desfase = desfase),
            opacidad = Pista(5.2f, 0f to 0f, 0.25f to 1f, 0.65f to 1f, 1f to 0f, desfase = desfase),
        ),
        delColorDelTexto = true,
    )
}

private fun mariposa(): List<CapaDeEscena> {
    val vuela = EnGrupo(
        270f, 300f,
        Movimiento(
            x = Pista(12f, 0f to 0f, 0.25f to -34f, 0.5f to 14f, 0.75f to -6f, 1f to 0f),
            y = Pista(12f, 0f to 0f, 0.25f to -62f, 0.5f to -30f, 0.75f to 46f, 1f to 0f),
        ),
    )
    return listOf(
        CapaDeEscena(
            "con_mariposa",
            Marco(242f, 276f, 56f, 46f, ejeY = 24f / 46f, giro = 18f, escala = 1.3f),
            Movimiento(ancho = vaiven(1f, 0.35f, ida = 0.28f)),
            vuela,
        ),
        CapaDeEscena(
            "con_mariposa_cuerpo",
            Marco(260f, 282f, 20f, 34f, ejeY = 18f / 34f, giro = 18f, escala = 1.3f),
            grupo = vuela,
        ),
    )
}

private val Cola = Movimiento(giro = vaiven(4f, -13f, ida = 1.9f))
private val Parpadeo =
    Pista(4.6f, 0f to 0f, 0.93f to 0f, 0.942f to 1f, 0.964f to 1f, 0.975f to 0f, 1f to 0f, ritmo = LinearEasing)

private val Curioso =
    Pista(9f, 0f to 0f, 0.12f to 0f, 0.2f to -10f, 0.38f to -10f, 0.46f to 0f, 0.58f to 0f, 0.66f to 7f, 0.86f to 7f, 1f to 0f)
private val Leyendo = Pista(8f, 0f to 9f, 0.08f to 9f, 0.44f to 12f, 0.52f to 7f, 0.62f to 7f, 1f to 9f)
private val Trabajando = Pista(5f, 0f to 7f, 0.3f to 9f, 0.6f to 6f, 1f to 7f)
private val Estudiando = Pista(10f, 0f to 5f, 0.4f to 5f, 0.5f to -7f, 0.7f to -7f, 0.8f to 5f, 1f to 5f)
private val AlRitmo = vaiven(-4f, 5f, ida = 1.3f)
private val Siguiendo = Pista(12f, 0f to 3f, 0.25f to -8f, 0.5f to -3f, 0.75f to 7f, 1f to 3f)
