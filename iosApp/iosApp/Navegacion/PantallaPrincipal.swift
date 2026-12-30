import SharedLogic
import SwiftUI

struct PantallaPrincipal: View {
    private let concentracion = EstadoConcentracionKt.ejemploConcentracion()

    var body: some View {
        TabView {
            Tab("Inicio", systemImage: "house.fill") {
                // Los botones cobran vida en la fase 2, junto con el ciclo.
                PantallaConcentracion(estado: concentracion, alReiniciar: {}, alPausar: {}, alSaltar: {})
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

#Preview {
    PantallaPrincipal()
}
