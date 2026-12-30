import SharedLogic
import SwiftUI

/// Crear cuenta e Iniciar sesión, en una hoja. Quien la abre le dice antes al presentador cuál de las dos mostrar.
struct Acceso: View {
    let modelo: Modelo<PresentadorAcceso, EstadoAcceso>
    let alEntrar: () -> Void

    @Environment(\.dismiss) private var cerrar

    var body: some View {
        NavigationStack {
            PantallaAcceso(
                estado: modelo.estado,
                alMandar: { correo, contrasena, repetida in
                    modelo.hacer {
                        $0.mandar(
                            correo: correo, contrasena: contrasena, repetida: repetida,
                            ahora: RelojKt.horaDelTelefono(), alTerminar: terminar
                        )
                    }
                },
                alEntrarCon: { opcion in
                    modelo.hacer {
                        $0.entrarCon(opcion: opcion, ahora: RelojKt.horaDelTelefono(), alTerminar: terminar)
                    }
                },
                alOlvidar: { correo in
                    modelo.hacer { $0.recuperarContrasena(correo: correo, alTerminar: modelo.refrescar) }
                },
                alCambiarDeModo: { modelo.hacer { $0.cambiarDeModo() } },
                alCerrarAviso: { modelo.hacer { $0.cerrarAviso() } }
            )
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancelar") { cerrar() }
                }
            }
        }
        .interactiveDismissDisabled(modelo.estado.esperando)
    }

    private func terminar(_ entro: KotlinBoolean) {
        modelo.refrescar()
        guard entro.boolValue else { return }
        cerrar()
        alEntrar()
    }
}
