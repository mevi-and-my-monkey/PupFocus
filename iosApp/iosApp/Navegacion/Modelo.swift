import Observation
import SharedLogic
import SwiftUI

@MainActor
@Observable
final class Modelo<Presentador, Estado> {
    private(set) var estado: Estado
    private let presentador: Presentador
    private let leer: (Presentador, Int64) -> Estado

    init(_ presentador: Presentador, leer: @escaping (Presentador, Int64) -> Estado) {
        self.presentador = presentador
        self.leer = leer
        estado = leer(presentador, RelojKt.horaDelTelefono())
    }

    func hacer(_ accion: (Presentador) -> Void) {
        accion(presentador)
        refrescar()
    }

    func refrescar() {
        estado = leer(presentador, RelojKt.horaDelTelefono())
    }
}

extension View {
    func alDia<P, E>(_ modelo: Modelo<P, E>, novedades: Int) -> some View {
        modifier(AlDia(novedades: novedades, refrescar: modelo.refrescar))
    }
}

private struct AlDia: ViewModifier {
    let novedades: Int
    let refrescar: () -> Void

    @Environment(\.scenePhase) private var fase

    func body(content: Content) -> some View {
        content
            .onAppear(perform: refrescar)
            .onChange(of: novedades) { refrescar() }
            .onChange(of: fase) { if fase == .active { refrescar() } }
    }
}
