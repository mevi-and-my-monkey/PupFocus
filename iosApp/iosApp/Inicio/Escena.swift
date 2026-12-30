import SwiftUI

/// Sol o luna, sillón y Ramón. Todo se apoya abajo: en pantallas altas crece el espacio de arriba.
struct EscenaDeRamon: View {
    /// Medidas del diseño desde el centro de abajo.
    struct Encuadre {
        /// Lo que asoma Ramón; con menos espacio, toda la escena se encoge.
        let alto: CGFloat
        let anchoDeRamon: CGFloat
        let derecha: CGFloat
        let bajoElPanel: CGFloat
        let sillon: CGFloat
        let conAstro: Bool

        static let concentracion = Encuadre(
            alto: 325, anchoDeRamon: 276, derecha: -3, bajoElPanel: 3, sillon: 201, conAstro: true
        )
        static let antesDeEmpezar = Encuadre(
            alto: 212, anchoDeRamon: 203, derecha: 10, bajoElPanel: 33, sillon: 124, conAstro: false
        )
    }

    let encuadre: Encuadre
    /// El sillón sigue debajo del panel para verse en sus esquinas redondas.
    private let sillonBajoElPanel: CGFloat = 44

    var body: some View {
        GeometryReader { espacio in
            let escala = min(1, espacio.size.height / encuadre.alto)
            ZStack(alignment: .bottom) {
                if encuadre.conAstro {
                    Astro()
                        .frame(width: 74 * escala, height: 74 * escala)
                        .offset(x: 113 * escala, y: -210 * escala)
                }
                Color(.verdeOscuro)
                    .clipShape(.rect(topLeadingRadius: 26, topTrailingRadius: 26))
                    .frame(height: encuadre.sillon * escala + sillonBajoElPanel)
                    .offset(y: sillonBajoElPanel)
                RamonSentado()
                    .frame(
                        width: encuadre.anchoDeRamon * escala,
                        height: encuadre.anchoDeRamon * escala / RamonSentado.proporcion
                    )
                    .offset(x: encuadre.derecha * escala, y: encuadre.bajoElPanel * escala)
            }
            .frame(width: espacio.size.width, height: espacio.size.height, alignment: .bottom)
        }
    }
}

private struct Astro: View {
    @Environment(\.colorScheme) private var modo

    var body: some View {
        GeometryReader { espacio in
            let lado = espacio.size.width
            if modo == .dark {
                Circle()
                    .fill(Color(.sol))
                    .offset(x: -0.18 * lado, y: -0.08 * lado)
                    .background(Color(red: 0.84, green: 0.78, blue: 0.60))
                    .clipShape(.circle)
            } else {
                Circle().fill(Color(.sol))
            }
        }
        .accessibilityHidden(true)
    }
}

struct Estrellas: View {
    /// Posición en la pantalla, de 0 a 1, y radio en puntos.
    private let estrellas: [(x: CGFloat, y: CGFloat, radio: CGFloat)] = [
        (0.50, 0.130, 1.6), (0.88, 0.282, 2.2), (0.12, 0.314, 1.8), (0.08, 0.456, 2.2),
    ]

    var body: some View {
        Canvas { lienzo, tamano in
            for estrella in estrellas {
                lienzo.punto(
                    x: tamano.width * estrella.x, y: tamano.height * estrella.y,
                    radio: estrella.radio, color: Color(.texto)
                )
            }
        }
        .accessibilityHidden(true)
    }
}

/// La tela del sillón: puntos verdes y naranjas alternados cada 22 puntos.
struct TelaDePuntos: View {
    private let paso: CGFloat = 22
    /// La fila de botones; más abajo va el menú y no lleva puntos.
    private let alto: CGFloat = 100

    var body: some View {
        Canvas { lienzo, tamano in
            for (fila, y) in stride(from: 0, through: min(alto, tamano.height), by: paso).enumerated() {
                let naranja = fila % 2 == 1
                for x in stride(from: naranja ? paso : 0, through: tamano.width, by: paso * 2) {
                    lienzo.punto(
                        x: x, y: y, radio: 2,
                        color: naranja ? Color(.naranja) : Color(red: 0.62, green: 0.73, blue: 0.57)
                    )
                }
            }
        }
        .accessibilityHidden(true)
    }
}

private extension GraphicsContext {
    func punto(x: CGFloat, y: CGFloat, radio: CGFloat, color: Color) {
        let marco = CGRect(x: x - radio, y: y - radio, width: radio * 2, height: radio * 2)
        fill(Path(ellipseIn: marco), with: .color(color))
    }
}
