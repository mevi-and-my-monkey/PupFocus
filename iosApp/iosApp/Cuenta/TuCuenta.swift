import SharedLogic
import SwiftUI

typealias ModeloCuenta = Modelo<PresentadorCuenta, any EstadoCuenta>

/// alCambiar avisa que cambió lo guardado en el teléfono: hay que volver a leer toda la app.
struct TuCuenta: View {
    let modelo: ModeloCuenta
    let alCambiar: () -> Void
    let alBorrar: () -> Void

    @Environment(\.dismiss) private var regresar

    var body: some View {
        Group {
            if let estado = modelo.estado as? ConCuenta {
                PantallaCuenta(
                    estado: estado,
                    alReintentar: guardar,
                    alCerrarSesion: {
                        modelo.hacer { $0.cerrarSesion() }
                        regresar()
                    },
                    alBorrar: {
                        modelo.hacer { $0.borrar(ahora: RelojKt.horaDelTelefono(), alTerminar: alBorrar) }
                    }
                )
            } else {
                Color(.pared).ignoresSafeArea()
            }
        }
        .task { guardar() }
    }

    private func guardar() {
        modelo.hacer { $0.guardarCopia(ahora: RelojKt.horaDelTelefono(), alTerminar: alCambiar) }
    }
}
