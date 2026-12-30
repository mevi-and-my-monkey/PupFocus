import SwiftUI

/// Un valor que se repite cada periodo, en segundos. Los puntos van de 0 a 1 dentro del periodo.
struct Pista {
    let periodo: Double
    let puntos: [(cuando: Double, valor: Double)]
    var desfase = 0.0
    var ritmo = UnitCurve.easeInOut

    init(_ periodo: Double, _ puntos: [(Double, Double)], desfase: Double = 0, ritmo: UnitCurve = .easeInOut) {
        self.periodo = periodo
        self.puntos = puntos.map { (cuando: $0.0, valor: $0.1) }
        self.desfase = desfase
        self.ritmo = ritmo
    }

    /// Va de un valor a otro y regresa.
    static func vaiven(_ desde: Double, _ hasta: Double, ida: Double, desfase: Double = 0) -> Pista {
        Pista(ida * 2, [(0, desde), (0.5, hasta), (1, desde)], desfase: desfase)
    }

    func en(_ segundos: Double) -> Double {
        let avance = vuelta(segundos + desfase, periodo)
        guard let sigue = puntos.firstIndex(where: { $0.cuando > avance }) else { return puntos[puntos.count - 1].valor }
        guard sigue > 0 else { return puntos[0].valor }
        let (antes, despues) = (puntos[sigue - 1], puntos[sigue])
        let parte = (avance - antes.cuando) / (despues.cuando - antes.cuando)
        return antes.valor + (despues.valor - antes.valor) * ritmo.value(at: parte)
    }
}

/// Qué parte del periodo ha pasado, de 0 a 1.
func vuelta(_ segundos: Double, _ periodo: Double) -> Double {
    (segundos / periodo).truncatingRemainder(dividingBy: 1)
}

/// Da los segundos de la escena. En pausa se detienen y después siguen desde ahí.
struct ConSegundos<Contenido: View>: View {
    let enMarcha: Bool
    @ViewBuilder let contenido: (Double) -> Contenido

    /// En este segundo todo se ve completo: así se queda con "reducir movimiento".
    @State private var llevaba = 3.0
    @State private var desde = Date.now
    @Environment(\.accessibilityReduceMotion) private var quieto

    var body: some View {
        let avanza = enMarcha && !quieto
        // 30 veces por segundo: la pantalla queda abierta mucho rato y así gasta menos batería.
        TimelineView(.animation(minimumInterval: 1 / 30, paused: !avanza)) { reloj in
            contenido(avanza ? llevaba + max(0, reloj.date.timeIntervalSince(desde)) : llevaba)
        }
        .onChange(of: avanza) {
            if avanza { desde = .now } else { llevaba += Date.now.timeIntervalSince(desde) }
        }
    }
}
