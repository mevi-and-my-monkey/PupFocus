import SwiftUI

struct PantallaPrincipal: View {
    let inicio: ModeloInicio

    var body: some View {
        TabView {
            Tab("Inicio", systemImage: "house.fill") {
                Inicio(modelo: inicio)
            }
            Tab("Rincón", systemImage: "lamp.table.fill") { PantallaPendiente(titulo: "Rincón") }
            Tab("Progreso", systemImage: "chart.bar.fill") { PantallaPendiente(titulo: "Progreso") }
            Tab("Ajustes", systemImage: "gearshape.fill") { PantallaPendiente(titulo: "Ajustes") }
        }
        .tint(Color(.accion))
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
