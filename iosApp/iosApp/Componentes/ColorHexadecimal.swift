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
