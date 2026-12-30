import Observation
import SharedLogic
import SwiftUI

/// Une un presentador compartido con SwiftUI: pide su estado y le manda acciones.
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
    /// Se vuelve a leer al mostrarse, al abrir la app, que puede ser otro día, y cuando cambia novedades.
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
