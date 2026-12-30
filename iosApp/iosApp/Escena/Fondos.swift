import SharedLogic
import SwiftUI

/// Va detrás del sillón, desde arriba de la pantalla hasta los botones.
struct FondoVivo: View {
    let fondo: Fondo
    let segundos: Double
    /// Hasta dónde llegan los textos: detrás de ellos casi se borra, para que siempre se lean.
    let letras: CGFloat

    @Environment(\.colorScheme) private var modo

    var body: some View {
        Canvas { lienzo, tamano in
            let cielo = Cielo(lienzo: lienzo, tamano: tamano, letras: letras, t: segundos, deNoche: modo == .dark)
            switch fondo {
            case .nubes: cielo.nubes(Cielo.deNubes)
            case .hojas: cielo.hojas()
            case .lluvia:
                cielo.lluvia()
                cielo.nubes(Cielo.deLluvia)
            case .pajaritos: cielo.pajaritos()
            case .estrellasFugaces: cielo.estrellas()
            // Las luciérnagas van delante de Ramón.
            default: break
            }
        }
        .accessibilityHidden(true)
    }
}

/// Van delante de Ramón, a los lados.
struct Luciernagas: View {
    let segundos: Double

    /// De 0 a 1 en el ancho, y puntos desde los botones.
    private static let lugares: [(x: CGFloat, abajo: CGFloat)] = [
        (0.05, 292), (0.13, 214), (0.06, 150), (0.12, 96), (0.04, 48), (0.22, 318), (0.95, 300),
        (0.84, 330), (0.97, 196), (0.88, 168), (0.95, 118), (0.90, 60), (0.55, 338),
    ]
    private static let vueloX = Pista(1, [(0, 0), (0.5, 12), (1, 0)])
    private static let vueloY = Pista(1, [(0, 0), (0.5, -18), (1, 0)])
    private static let brillo = Pista(1, [(0, 0.1), (0.3, 1), (0.5, 0.25), (0.75, 1), (1, 0.1)])
    /// Para que no se corten las que vuelan por arriba.
    private let margen: CGFloat = 60

    var body: some View {
        Canvas { lienzo, tamano in
            for (i, lugar) in Self.lugares.enumerated() {
                let pasa = vuelta(segundos + azar(i, 1) * 8, 5 + azar(i, 2) * 3)
                let centro = CGPoint(
                    x: lugar.x * tamano.width + Self.vueloX.en(pasa),
                    y: tamano.height - lugar.abajo + Self.vueloY.en(pasa)
                )
                let brillo = Self.brillo.en(pasa)
                lienzo.circulo(centro, 8, luz.opacity(0.22 * brillo))
                lienzo.circulo(centro, 2.8, luz.opacity(brillo))
            }
        }
        .padding(.top, -margen)
        .accessibilityHidden(true)
    }
}

private let luz = Color(red: 1, green: 0.914, blue: 0.659)

/// Siempre el mismo número para la misma pareja, de 0 a 1: así las dos apps se ven igual.
private func azar(_ i: Int, _ cual: Int) -> Double {
    let revuelto = (i + 1) * 7_919 + (cual + 1) * 104_729
    return Double((revuelto ^ (revuelto >> 5)) * 48_271 % 1_009) / 1_009
}

private struct Cielo {
    let lienzo: GraphicsContext
    let tamano: CGSize
    let letras: CGFloat
    let t: Double
    let deNoche: Bool

    struct Nube {
        let y: CGFloat
        let tamano: CGFloat
        let periodo: Double
        let desfase: Double
    }

    static let deNubes = [
        Nube(y: 0.15, tamano: 1.1, periodo: 60, desfase: 14), Nube(y: 0.37, tamano: 0.8, periodo: 46, desfase: 30),
        Nube(y: 0.51, tamano: 0.95, periodo: 74, desfase: 55), Nube(y: 0.27, tamano: 0.6, periodo: 52, desfase: 4),
    ]
    static let deLluvia = [
        Nube(y: 0.43, tamano: 1.15, periodo: 90, desfase: 62), Nube(y: 0.13, tamano: 0.9, periodo: 80, desfase: 22),
    ]

    private func opacidad(_ y: CGFloat) -> Double {
        0.27 + 0.73 * min(1, max(0, (y - letras + 24) / 24))
    }

    func nubes(_ nubes: [Nube]) {
        let color = deNoche ? Color(red: 0.2, green: 0.251, blue: 0.416) : Color(red: 0.984, green: 0.886, blue: 0.769)
        for nube in nubes {
            var aqui = lienzo
            aqui.translateBy(
                x: -120 + (tamano.width + 130) * vuelta(t + nube.desfase, nube.periodo), y: nube.y * tamano.height
            )
            aqui.scaleBy(x: nube.tamano, y: nube.tamano)
            aqui.fill(Path(roundedRect: CGRect(x: 0, y: 15, width: 98, height: 25), cornerRadius: 12.5), with: .color(color))
            aqui.circulo(CGPoint(x: 38, y: 20), 20, color)
            aqui.circulo(CGPoint(x: 68, y: 22), 14, color)
        }
    }

    private static let coloresDeHojas = [
        Color(red: 0.878, green: 0.451, blue: 0.169), Color(red: 0.498, green: 0.624, blue: 0.447),
        Color(red: 0.639, green: 0.227, blue: 0.294), Color(red: 0.851, green: 0.604, blue: 0.169),
    ]
    private static let hoja = Path { trazo in
        trazo.move(to: CGPoint(x: 0, y: -11))
        trazo.addQuadCurve(to: CGPoint(x: 0, y: 12), control: CGPoint(x: 11, y: -3))
        trazo.addQuadCurve(to: CGPoint(x: 0, y: -11), control: CGPoint(x: -11, y: -3))
    }

    func hojas() {
        let rabito = Color(red: 0.42, green: 0.275, blue: 0.188).opacity(0.6)
        for i in 0..<9 {
            let periodo = 11 + azar(i, 3) * 6
            let y = -30 + (tamano.height + 30) * vuelta(t + azar(i, 4) * 17, periodo)
            let mece = Pista.vaiven(0, 1, ida: periodo / 4).en(t)
            var aqui = lienzo
            aqui.opacity = opacidad(y)
            aqui.translateBy(x: (Double(i) + 0.2 + azar(i, 5) * 0.6) / 9 * tamano.width - 14 + 28 * mece, y: y)
            aqui.rotate(by: .degrees(-35 + 85 * mece))
            aqui.fill(Self.hoja, with: .color(Self.coloresDeHojas[i % Self.coloresDeHojas.count]))
            aqui.linea(CGPoint(x: 0, y: -7), CGPoint(x: 0, y: 16), 1.4, rabito)
        }
    }

    func lluvia() {
        let gota = deNoche ? Color(red: 0.557, green: 0.608, blue: 0.78) : Color(red: 0.435, green: 0.604, blue: 0.584)
        for i in 0..<Int(tamano.width / 12.6) {
            let cae = vuelta(t + azar(i, 6) * 2.3, 1.5 + azar(i, 7) * 0.8)
            let y = -30 + (tamano.height + 30) * cae
            let x = (Double(i) + 0.5) * 12.6 + 12 - 32 * cae
            lienzo.linea(
                CGPoint(x: x, y: y), CGPoint(x: x - 1.6, y: y + 12 + azar(i, 8) * 7), 2.2,
                gota.opacity((0.45 + azar(i, 9) * 0.4) * opacidad(y))
            )
        }
    }

    private static let aves: [(abajoDeLasLetras: CGFloat, tamano: CGFloat, periodo: Double, desfase: Double)] = [
        (17, 1, 26, 3), (37, 0.7, 26, 1.8), (9, 0.75, 26, 1), (87, 0.85, 34, 31),
    ]
    private static let aleteo = Pista.vaiven(1, -0.35, ida: 0.7)
    private static let alas = Path { trazo in
        trazo.move(to: CGPoint(x: -15, y: -8))
        trazo.addQuadCurve(to: CGPoint(x: 0, y: 1), control: CGPoint(x: -7, y: -9))
        trazo.addQuadCurve(to: CGPoint(x: 15, y: -8), control: CGPoint(x: 7, y: -9))
    }

    func pajaritos() {
        for ave in Self.aves {
            let avance = vuelta(t + ave.desfase, ave.periodo)
            var aqui = lienzo
            aqui.translateBy(
                x: -40 + (tamano.width + 80) * avance, y: letras + ave.abajoDeLasLetras + 12 - 20 * avance
            )
            aqui.scaleBy(x: ave.tamano, y: ave.tamano)
            let alas = Self.alas.applying(.init(scaleX: 1, y: Self.aleteo.en(t + ave.desfase)))
            aqui.stroke(
                alas, with: .color(Color(.texto).opacity(0.75)), style: StrokeStyle(lineWidth: 3.2, lineCap: .round)
            )
        }
    }

    /// Su opacidad y lo que ha recorrido.
    private static let brilloFugaz = Pista(9, [(0, 0), (0.72, 0), (0.74, 1), (0.84, 0), (1, 0)])
    private static let caminoFugaz = Pista(9, [(0, 0), (0.72, 0), (0.84, 1), (1, 1)])

    func estrellas() {
        for i in 0..<24 {
            let titila = Pista.vaiven(1, 0.25, ida: 1.25 + azar(i, 10) * 1.25, desfase: azar(i, 11) * 5)
            lienzo.circulo(
                CGPoint(x: azar(i, 12) * tamano.width, y: (0.06 + azar(i, 13) * 0.55) * tamano.height),
                1 + azar(i, 14) * 1.4, Color(.texto).opacity(titila.en(t))
            )
        }
        for (x, y, desfase) in [(0.91, 0.17, 6.0), (0.67, 0.40, 1.0)] {
            let brillo = Self.brilloFugaz.en(t + desfase)
            let lejos = Self.caminoFugaz.en(t + desfase)
            let punta = CGPoint(x: x * tamano.width - 190 * lejos, y: y * tamano.height + 95 * lejos)
            lienzo.linea(punta, CGPoint(x: punta.x + 46, y: punta.y - 23), 2.5, luz.opacity(0.6 * brillo))
            lienzo.circulo(punta, 3, luz.opacity(brillo))
        }
    }
}

private extension GraphicsContext {
    func circulo(_ centro: CGPoint, _ radio: CGFloat, _ color: Color) {
        let marco = CGRect(x: centro.x - radio, y: centro.y - radio, width: radio * 2, height: radio * 2)
        fill(Path(ellipseIn: marco), with: .color(color))
    }

    func linea(_ desde: CGPoint, _ hasta: CGPoint, _ grueso: CGFloat, _ color: Color) {
        let trazo = Path { $0.move(to: desde); $0.addLine(to: hasta) }
        stroke(trazo, with: .color(color), style: StrokeStyle(lineWidth: grueso, lineCap: .round))
    }
}
