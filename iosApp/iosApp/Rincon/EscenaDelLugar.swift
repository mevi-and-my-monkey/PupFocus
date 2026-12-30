import SharedLogic
import SwiftUI

/// La escena mide 320 × 336 y crece hasta llenar el ancho, apoyada abajo.
/// Con poco alto se encoge: el fondo se estira a los lados y los objetos quedan al centro.
struct EscenaDelLugar: View {
    let estado: EstadoRincon

    @Environment(\.colorScheme) private var modo
    private let ancho: CGFloat = 320
    private let alto: CGFloat = 336
    /// Lo que sigue debajo del panel, para verse en sus esquinas redondas.
    private let bajoElPanel: CGFloat = 10

    var body: some View {
        GeometryReader { espacio in
            let escala = max(0, min(espacio.size.width / ancho, (espacio.size.height + bajoElPanel) / alto))
            ZStack(alignment: .bottom) {
                estado.lugar.piso.frame(height: 40).offset(y: 40)
                Image("lugar_\(estado.lugar.id)_\(modo == .dark ? "noche" : "dia")")
                    .resizable()
                    .frame(height: alto * escala)
                    .offset(y: bajoElPanel)
                    .accessibilityHidden(true)
                ZStack(alignment: .topLeading) {
                    if estado.cerrado { siluetas } else { habitado(escala) }
                }
                .frame(width: ancho * escala, height: alto * escala)
                .offset(y: bajoElPanel)
            }
            .frame(width: espacio.size.width, height: espacio.size.height, alignment: .bottom)
        }
    }

    @ViewBuilder
    private func habitado(_ escala: CGFloat) -> some View {
        ForEach(estado.detras, id: \.self) { Objeto(id: $0) }
        // Izquierda, arriba y ancho, como en la guía.
        switch estado.lugar {
        case .sala:
            RamonDuerme().en(62, 162, 196, proporcion: RamonDuerme.proporcion, escala: escala)
        case .recamara:
            // La cobija sube y baja con él.
            ZStack(alignment: .topLeading) {
                RamonDuerme(respira: false).en(62, 158, 196, proporcion: RamonDuerme.proporcion, escala: escala)
                ForEach(estado.delante, id: \.self) { Objeto(id: $0) }
            }
            .respiraDormido(.enSuCama)
        case .cocina:
            RamonSentado().en(72, 20, 170, proporcion: RamonSentado.proporcion, escala: escala)
        default:
            RamonCelebra().en(66, 20, 170, proporcion: RamonSentado.proporcion, escala: escala)
        }
    }

    /// Se juntan antes de aclararlas, para que no se noten donde se enciman.
    private var siluetas: some View {
        ZStack {
            ForEach(estado.detras, id: \.self) { Objeto(id: $0, enSilueta: true) }
        }
        .foregroundStyle(.black)
        .compositingGroup()
        .opacity(0.2)
    }
}

private struct Objeto: View {
    let id: String
    var enSilueta = false

    var body: some View {
        Image("objeto_\(id)")
            .renderingMode(enSilueta ? .template : .original)
            .resizable()
            .accessibilityHidden(true)
    }
}

private extension View {
    func en(
        _ izquierda: CGFloat, _ arriba: CGFloat, _ ancho: CGFloat, proporcion: CGFloat, escala: CGFloat
    ) -> some View {
        frame(width: ancho * escala, height: ancho * escala / proporcion)
            .offset(x: izquierda * escala, y: arriba * escala)
    }
}

/// Los colores de la orilla de cada imagen, para que siga más allá de ella.
extension Lugar {
    var id: String { name.lowercased() }

    var pared: Color {
        switch self {
        case .sala: Color(.pared)
        case .recamara: Color(dia: 0xC8D5D9, noche: 0x2A334F)
        case .cocina: Color(dia: 0xF8DFA0, noche: 0x33304F)
        default: Color(dia: 0xBEE0E9, noche: 0x141D3A)
        }
    }

    var piso: Color {
        switch self {
        case .sala, .recamara: Color(dia: 0xD29A6B, noche: 0x493948)
        case .cocina: Color(dia: 0xE3B98C, noche: 0x463A4C)
        default: Color(dia: 0x8DB37A, noche: 0x2B4E47)
        }
    }
}
