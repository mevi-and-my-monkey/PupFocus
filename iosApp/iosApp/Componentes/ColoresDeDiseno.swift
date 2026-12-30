import SharedLogic
import SwiftUI

extension Color {
    /// Colores que solo usa una pantalla, en hexadecimal.
    init(dia: Int, noche: Int) {
        self.init(uiColor: UIColor { modo in
            let hex = modo.userInterfaceStyle == .dark ? noche : dia
            return UIColor(
                red: CGFloat(hex >> 16 & 0xFF) / 255,
                green: CGFloat(hex >> 8 & 0xFF) / 255,
                blue: CGFloat(hex & 0xFF) / 255,
                alpha: 1
            )
        })
    }

    init(fijo hex: Int) { self.init(dia: hex, noche: hex) }
}

/// Los libros de la repisa, de lunes a domingo, y las marcas del historial.
enum ColoresDeLibros {
    static let repisa = Color(fijo: 0x794626)

    /// El diseño no muestra ningún domingo con tiempo: lleva el color del lunes.
    static let semana = [
        Color(dia: 0xA3394B, noche: 0xEB536C), Color(dia: 0x1F4D45, noche: 0x2D7264),
        Color(dia: 0xD9772F, noche: 0xFEAC42), Color(dia: 0x2B4A78, noche: 0x406BAE),
        Color(dia: 0x7A5230, noche: 0xB17645), Color(dia: 0x607F5B, noche: 0x89B783),
        Color(dia: 0xA3394B, noche: 0xEB536C),
    ]

    static func de(_ actividad: Actividad) -> Color {
        switch actividad {
        case .leer: semana[0]
        case .trabajar: semana[2]
        default: Color(dia: 0x2F7566, noche: 0x43A993)
        }
    }
}
