import SharedLogic
import SwiftUI

/// La semana, los retratos y, desde ahí, el historial.
struct Progreso: View {
    let progreso: Modelo<PresentadorProgreso, any EstadoProgreso>
    let historial: Modelo<PresentadorHistorial, EstadoHistorial>
    let alEmpezar: () -> Void

    var body: some View {
        NavigationStack {
            Group {
                if let estado = progreso.estado as? ProgresoConSesiones {
                    PantallaProgreso(estado: estado) {
                        PantallaHistorial(estado: historial.estado) { actividad in
                            historial.hacer { $0.filtrar(actividad: actividad) }
                        }
                    }
                } else {
                    PantallaProgresoVacio(alEmpezar: alEmpezar)
                }
            }
            .navigationTitle("Tu progreso")
        }
        .tint(Color(.texto))
    }
}
