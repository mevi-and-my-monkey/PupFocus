import ActivityKit
import Foundation

struct AtributosDelTiempo: ActivityAttributes {
    struct ContentState: Codable, Hashable {
        let actual: Tarjeta
        let siguiente: Tarjeta?

        func tarjeta(vencida: Bool) -> Tarjeta { vencida ? siguiente ?? actual : actual }
    }

    struct Tarjeta: Codable, Hashable {
        let titulo: String
        let detalle: String
        let ramonDuerme: Bool
        let reloj: Reloj?
        let botones: [Boton]
    }

    enum Reloj: Codable, Hashable {
        case corriendo(ClosedRange<Date>, hasta: String)
        case detenido(texto: String, hablado: String, avance: Double)
    }

    struct Boton: Codable, Hashable {
        let accion: String
        let texto: String
    }
}
