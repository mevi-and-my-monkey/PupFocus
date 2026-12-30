import ActivityKit
import Foundation

/// Lo que la app le pasa a la Live Activity. Los textos ya vienen hechos: la extensión solo dibuja.
struct AtributosDelTiempo: ActivityAttributes {
    struct ContentState: Codable, Hashable {
        let actual: Tarjeta
        /// La que se ve cuando pasa la hora de actual y la app no se ha abierto.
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
