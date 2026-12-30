import SharedLogic
import SwiftUI

/// Las capas de cada pose, de atrás hacia adelante. Las medidas son las de la guía, "Poses al concentrarse".
struct Poses {
    let atuendo: Atuendo
    let conParpados: Bool

    func capas(_ pose: Pose) -> [CapaDeEscena] {
        switch pose {
        case .lee: sentado(.leyendo, conLentes: true) + libro()
        case .trabaja: sentado(.trabajando) + computadora
        case .estudia: sentado(.estudiando) + taza
        case .musica: sentado(.alRitmo, conAudifonos: true) + notas([(34, 250), (288, 215), (20, 200)])
        case .mariposa: sentado(.siguiendo) + mariposa
        case .leeEchado: echado
        case .dePaseo: dePaseo
        case .seAsoma: seAsoma
        case .miraElCielo: miraElCielo
        case .panzaArriba: panzaArriba
        case .juega: juega
        default: sentado(.curioso)
        }
    }

    private func sentado(_ gesto: Pista, conLentes: Bool = false, conAudifonos: Bool = false) -> [CapaDeEscena] {
        let marco = Marco.cabeza(146, 355)
        let respira = respira(157, 531)
        var cola = marco
        cola.eje = UnitPoint(x: 0.69, y: 0.766)
        return [
            CapaDeEscena("ramon_cola_sentado", cola, .cola, grupo: respira),
            CapaDeEscena("ramon_ropa_torso", marco, grupo: respira),
        ] + cabeza(marco, gesto, respira, conLentes: conLentes, conAudifonos: conAudifonos)
    }

    private var echado: [CapaDeEscena] {
        [
            CapaDeEscena("ramon_cola_sentado", .cola(70, 502, escala: 0.62, giro: 8), .cola),
            sombra,
            CapaDeEscena("pose_echado_cuerpo", Marco(x: 20, y: 385, ancho: 240, alto: 155), grupo: respira(160, 528)),
            CapaDeEscena("pose_echado_patas", Marco(x: 100, y: 485, ancho: 200, alto: 55)),
        ] + cabeza(.cabeza(166, 428, escala: 0.95, giro: 2), .leyendo, conLentes: true)
            + libro { $0.alTamano(0.76, x: 128, y: 127) }
    }

    private var dePaseo: [CapaDeEscena] {
        [
            CapaDeEscena("ramon_cola_sentado", .cola(66, 386, escala: 0.66, giro: 6), .cola),
            sombra,
            pataDePie(1, x: 70, y: 404, alto: 136, desfase: 0.75),
            pataDePie(2, x: 182, y: 404, alto: 136),
            pataDePie(3, x: 44, y: 398, alto: 142),
            pataDePie(4, x: 154, y: 398, alto: 142, desfase: 0.75),
            CapaDeEscena("pose_pie_cuerpo", Marco(x: 36, y: 340, ancho: 204, alto: 120)),
        ] + cabeza(.cabeza(204, 356, escala: 0.8), .curioso)
    }

    private func pataDePie(_ numero: Int, x: CGFloat, y: CGFloat, alto: CGFloat, desfase: Double = 0) -> CapaDeEscena {
        CapaDeEscena(
            "pose_pie_pata\(numero)",
            Marco(x: x, y: y, ancho: 64, alto: alto, eje: UnitPoint(x: 0.5, y: 6 / alto)),
            Movimiento(giro: .vaiven(-9, 9, ida: 1.5, desfase: desfase))
        )
    }

    private var seAsoma: [CapaDeEscena] {
        let sube = Pista(10, [(0, 120), (0.14, 0), (0.7, 0), (0.84, 34), (1, 120)])
        return cabeza(.cabeza(140, 500, escala: 1.12), .curioso, EnGrupo(160, 528, Movimiento(y: sube)))
            + [CapaDeEscena("pose_asomado_patas", Marco(x: 16, y: 484, ancho: 288, alto: 50))]
    }

    private var miraElCielo: [CapaDeEscena] {
        let mira = EnGrupo(160, 350, Movimiento(giro: Pista(
            11, [(0, 0), (0.2, 0), (0.38, -7), (0.58, -7), (0.74, 6), (0.88, 6), (1, 0)]
        )))
        var capas = [
            CapaDeEscena("ramon_cola_sentado", .cola(214, 502, escala: 0.95, volteada: false), .cola),
            sombra,
            CapaDeEscena("pose_espaldas_cuerpo", Marco(x: 50, y: 325, ancho: 220, alto: 215), grupo: respira(160, 528)),
        ]
        switch atuendo.cuello {
        case "paliacate":
            capas.append(CapaDeEscena("pose_espaldas_paliacate", Marco(x: 96, y: 336, ancho: 128, alto: 92)))
        case "corbata":
            capas.append(CapaDeEscena("pose_espaldas_corbata", Marco(x: 96, y: 336, ancho: 128, alto: 60)))
        case "capa":
            capas.append(CapaDeEscena("pose_espaldas_capa", Marco(x: 56, y: 336, ancho: 208, alto: 180)))
        default: break
        }
        capas.append(CapaDeEscena("pose_espaldas_cabeza", Marco(x: 46, y: 205, ancho: 228, alto: 175), grupo: mira))
        if atuendo.gorro {
            capas.append(CapaDeEscena("pose_espaldas_gorro", Marco(x: 90, y: 180, ancho: 140, alto: 95), grupo: mira))
        }
        return capas
    }

    private var panzaArriba: [CapaDeEscena] {
        func acostado(_ marco: Marco) -> Marco { marco.alTamano(0.88, x: 16, y: 63.36) }
        func pata(_ numero: Int, x: CGFloat, y: CGFloat, desfase: Double) -> CapaDeEscena {
            CapaDeEscena(
                "pose_panza_pata\(numero)",
                acostado(Marco(x: x, y: y, ancho: 100, alto: 108, eje: UnitPoint(x: 0.62, y: 86.0 / 108))),
                Movimiento(giro: .vaiven(-7, 8, ida: 2.6, desfase: desfase))
            )
        }
        return [
            CapaDeEscena("ramon_cola_sentado", acostado(.cola(48, 512, escala: 0.62, giro: -20)), .cola),
            sombra,
            pata(1, x: 20, y: 376, desfase: 1.3),
            pata(2, x: 110, y: 370, desfase: 0.6),
            CapaDeEscena(
                "pose_panza_cuerpo", acostado(Marco(x: 20, y: 426, ancho: 214, alto: 114)), grupo: respira(148, 528)
            ),
            pata(3, x: -6, y: 388, desfase: 0),
            pata(4, x: 84, y: 376, desfase: 1.9),
        ] + cabeza(
            acostado(.cabeza(210, 462, escala: 0.82, giro: 84, volteada: true)), .alRitmo, conAudifonos: true
        ) + notas([(150, 286), (222, 262), (84, 276)])
    }

    private var juega: [CapaDeEscena] {
        [
            CapaDeEscena("ramon_cola_sentado", .cola(60, 388, escala: 0.72, giro: 22), .cola),
            sombra,
            CapaDeEscena("pose_juega_cuerpo", Marco(x: 24, y: 350, ancho: 250, alto: 190)),
        ] + cabeza(.cabeza(182, 430, escala: 0.86, giro: 6), .curioso) + [
            CapaDeEscena(
                "con_pelota", Marco(x: 266, y: 490, ancho: 40, alto: 40), Movimiento(y: .vaiven(0, -34, ida: 1.6))
            ),
        ]
    }

    /// La cabeza con su ropa. La prenda del cuello queda detrás y no gira.
    private func cabeza(
        _ marco: Marco, _ gesto: Pista, _ grupo: EnGrupo? = nil, conLentes: Bool = false, conAudifonos: Bool = false
    ) -> [CapaDeEscena] {
        func capa(_ nombre: String, opacidad: Pista? = nil) -> CapaDeEscena {
            CapaDeEscena(nombre, marco, Movimiento(giro: gesto, opacidad: opacidad), grupo: grupo)
        }
        var capas: [CapaDeEscena] = []
        if let cuello = atuendo.cuello { capas.append(CapaDeEscena("ramon_ropa_\(cuello)", marco, grupo: grupo)) }
        capas.append(capa("ramon_ropa_cabeza"))
        if conParpados { capas.append(capa("ramon_parpados", opacidad: .parpadeo)) }
        if conLentes || atuendo.lentes { capas.append(capa("ramon_ropa_lentes")) }
        if atuendo.gorro { capas.append(capa("ramon_ropa_gorro")) }
        if conAudifonos { capas.append(capa("ramon_ropa_audifonos")) }
        return capas
    }
}

private let sombra = CapaDeEscena("pose_sombra", Marco(x: 0, y: 518, ancho: 320, alto: 18))

private func respira(_ x: CGFloat, _ y: CGFloat) -> EnGrupo {
    EnGrupo(x, y, Movimiento(ancho: .vaiven(1, 1.008, ida: 1.9), alto: .vaiven(1, 1.018, ida: 1.9)))
}

private func libro(_ donde: (Marco) -> Marco = { $0 }) -> [CapaDeEscena] {
    [
        CapaDeEscena("con_libro", donde(Marco(x: 56, y: 464, ancho: 188, alto: 70))),
        CapaDeEscena(
            "con_hoja",
            donde(Marco(x: 146, y: 460, ancho: 92, alto: 66, eje: UnitPoint(x: 4.0 / 92, y: 40.0 / 66))),
            Movimiento(
                ancho: Pista(8, [(0, 1), (0.55, 1), (0.75, -1), (1, -1)]),
                opacidad: Pista(8, [(0, 0), (0.14, 1), (0.75, 1), (0.76, 0), (1, 0)])
            )
        ),
    ]
}

private let computadora = [
    CapaDeEscena(
        "con_brillo", Marco(x: 88, y: 414, ancho: 128, alto: 72),
        Movimiento(opacidad: Pista(4, [(0, 0.25), (0.4, 0.5), (0.55, 0.32), (1, 0.25)]))
    ),
    CapaDeEscena("con_computadora", Marco(x: 60, y: 444, ancho: 184, alto: 90)),
]

private let taza = [CapaDeEscena("con_taza", Marco(x: 18, y: 446, ancho: 298, alto: 88))]
    + [0, 1.2, 2.4].enumerated().map { i, desfase in
        CapaDeEscena(
            "con_vapor", Marco(x: 240 + 9 * CGFloat(i), y: 416, ancho: 16, alto: 34),
            Movimiento(
                y: Pista(3.6, [(0, 6), (1, -22)], desfase: desfase),
                opacidad: Pista(3.6, [(0, 0), (0.35, 0.8), (1, 0)], desfase: desfase)
            )
        )
    }

/// Suben y se borran, una después de otra.
private func notas(_ lugares: [(x: CGFloat, y: CGFloat)]) -> [CapaDeEscena] {
    zip(lugares, [0, 1.8, 3.4]).enumerated().map { i, nota in
        let (lugar, desfase) = nota
        return CapaDeEscena(
            i == 0 ? "con_notas" : "con_nota",
            Marco(x: lugar.x - 8, y: lugar.y - 6, ancho: i == 0 ? 34 : 24, alto: 34),
            Movimiento(
                giro: Pista(5.2, [(0, -8), (1, 10)], desfase: desfase),
                x: Pista(5.2, [(0, 0), (1, 8)], desfase: desfase),
                y: Pista(5.2, [(0, 14), (1, -64)], desfase: desfase),
                opacidad: Pista(5.2, [(0, 0), (0.25, 1), (0.65, 1), (1, 0)], desfase: desfase)
            ),
            delColorDelTexto: true
        )
    }
}

private let mariposa: [CapaDeEscena] = {
    let vuela = EnGrupo(270, 300, Movimiento(
        x: Pista(12, [(0, 0), (0.25, -34), (0.5, 14), (0.75, -6), (1, 0)]),
        y: Pista(12, [(0, 0), (0.25, -62), (0.5, -30), (0.75, 46), (1, 0)])
    ))
    return [
        CapaDeEscena(
            "con_mariposa",
            Marco(x: 242, y: 276, ancho: 56, alto: 46, eje: UnitPoint(x: 0.5, y: 24.0 / 46), giro: 18, escala: 1.3),
            Movimiento(ancho: .vaiven(1, 0.35, ida: 0.28)),
            grupo: vuela
        ),
        CapaDeEscena(
            "con_mariposa_cuerpo",
            Marco(x: 260, y: 282, ancho: 20, alto: 34, eje: UnitPoint(x: 0.5, y: 18.0 / 34), giro: 18, escala: 1.3),
            grupo: vuela
        ),
    ]
}()

private extension Movimiento {
    static let cola = Movimiento(giro: .vaiven(4, -13, ida: 1.9))
}

private extension Pista {
    static let parpadeo = Pista(
        4.6, [(0, 0), (0.93, 0), (0.942, 1), (0.964, 1), (0.975, 0), (1, 0)], ritmo: .linear
    )
    static let curioso = Pista(
        9, [(0, 0), (0.12, 0), (0.2, -10), (0.38, -10), (0.46, 0), (0.58, 0), (0.66, 7), (0.86, 7), (1, 0)]
    )
    static let leyendo = Pista(8, [(0, 9), (0.08, 9), (0.44, 12), (0.52, 7), (0.62, 7), (1, 9)])
    static let trabajando = Pista(5, [(0, 7), (0.3, 9), (0.6, 6), (1, 7)])
    static let estudiando = Pista(10, [(0, 5), (0.4, 5), (0.5, -7), (0.7, -7), (0.8, 5), (1, 5)])
    static let alRitmo = vaiven(-4, 5, ida: 1.3)
    static let siguiendo = Pista(12, [(0, 3), (0.25, -8), (0.5, -3), (0.75, 7), (1, 3)])
}
