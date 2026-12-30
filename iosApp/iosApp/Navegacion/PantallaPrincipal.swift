import SwiftUI

struct PantallaPrincipal: View {
    let inicio: ModeloInicio
    /// Dice si Inicio está a la vista: ahí el aviso no hace falta, porque la pantalla ya lo cuenta.
    let alVerInicio: (Bool) -> Void

    @Environment(\.scenePhase) private var fase
    @State private var lugar = Lugar.inicio

    private enum Lugar { case inicio, rincon, progreso, ajustes }

    var body: some View {
        TabView(selection: $lugar) {
            Tab("Inicio", systemImage: "house.fill", value: .inicio) { Inicio(modelo: inicio) }
            Tab("Rincón", systemImage: "lamp.table.fill", value: .rincon) { PantallaPendiente(titulo: "Rincón") }
            Tab("Progreso", systemImage: "chart.bar.fill", value: .progreso) { PantallaPendiente(titulo: "Progreso") }
            Tab("Ajustes", systemImage: "gearshape.fill", value: .ajustes) { PantallaPendiente(titulo: "Ajustes") }
        }
        .tint(Color(.accion))
        // Sigue el reloj en cualquier pestaña, para anotar cada sesión aunque Inicio no esté a la vista.
        .task(id: Momento(visible: fase != .background, acciones: inicio.acciones)) {
            if fase != .background { await inicio.seguirElReloj() }
        }
        .onChange(of: fase, initial: true) {
            if fase == .active { inicio.hacer { p, ahora in p.alAbrirLaApp(ahora: ahora) } }
        }
        .onChange(of: lugar, initial: true) { alVerInicio(lugar == .inicio) }
    }

    /// Al volver a la app, o después de una acción, el reloj se vuelve a consultar de inmediato.
    private struct Momento: Equatable {
        let visible: Bool
        let acciones: Int
    }
}

/// Solo el título, mientras llega la fase de cada lugar.
private struct PantallaPendiente: View {
    let titulo: String

    var body: some View {
        NavigationStack {
            Color(.pared)
                .ignoresSafeArea()
                .navigationTitle(titulo)
        }
    }
}
