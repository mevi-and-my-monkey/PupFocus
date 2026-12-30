import SwiftUI

enum Diseno {
    static let tamano = CGSize(width: 320, height: 640)
    static let dondeEmpiezaElPanel: CGFloat = 528
}

struct Marco {
    var x: CGFloat
    var y: CGFloat
    var ancho: CGFloat
    var alto: CGFloat
    var eje = UnitPoint.center
    var giro = 0.0
    var escala: CGFloat = 1
    var volteado = false

    func alTamano(_ tamano: CGFloat, x: CGFloat, y: CGFloat) -> Marco {
        var otro = self
        otro.x = x + self.x * tamano
        otro.y = y + self.y * tamano
        otro.ancho = ancho * tamano
        otro.alto = alto * tamano
        return otro
    }

    static func cabeza(_ x: CGFloat, _ y: CGFloat, escala: CGFloat = 1, giro: Double = 0, volteada: Bool = false) -> Marco {
        Marco(
            x: x - 127, y: y - 287, ancho: 276, alto: 463,
            eje: UnitPoint(x: 0.46, y: 0.62), giro: giro, escala: escala, volteado: volteada
        )
    }

    static func cola(_ x: CGFloat, _ y: CGFloat, escala: CGFloat, giro: Double = 0, volteada: Bool = true) -> Marco {
        Marco(
            x: x - 190, y: y - 355, ancho: 276, alto: 463,
            eje: UnitPoint(x: 0.69, y: 0.766), giro: giro, escala: escala, volteado: volteada
        )
    }
}

struct Movimiento {
    var giro: Pista?
    var ancho: Pista?
    var alto: Pista?
    var x: Pista?
    var y: Pista?
    var opacidad: Pista?
}

struct EnGrupo {
    let eje: UnitPoint
    let movimiento: Movimiento

    init(_ x: CGFloat, _ y: CGFloat, _ movimiento: Movimiento) {
        eje = UnitPoint(x: x / Diseno.tamano.width, y: y / Diseno.tamano.height)
        self.movimiento = movimiento
    }
}

struct CapaDeEscena {
    let nombre: String
    let marco: Marco
    var movimiento: Movimiento?
    var grupo: EnGrupo?
    var delColorDelTexto = false

    init(
        _ nombre: String, _ marco: Marco, _ movimiento: Movimiento? = nil,
        grupo: EnGrupo? = nil, delColorDelTexto: Bool = false
    ) {
        self.nombre = nombre
        self.marco = marco
        self.movimiento = movimiento
        self.grupo = grupo
        self.delColorDelTexto = delColorDelTexto
    }
}
