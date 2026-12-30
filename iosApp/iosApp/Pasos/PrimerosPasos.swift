import SharedLogic
import SwiftUI

/// Lo que se ve la primera vez que se abre la app.
struct PrimerosPasos: View {
    let modelo: Modelo<PresentadorPasos, EstadoPasos>
    let acceso: Modelo<PresentadorAcceso, EstadoAcceso>
    /// Ya hay cuenta, quizá con su avance.
    let alEntrar: () -> Void

    @State private var entrando = false
    @Environment(\.accessibilityReduceMotion) private var reducirMovimiento

    var body: some View {
        if modelo.estado.paso == .bienvenida {
            PantallaBienvenida(
                alCrearCuenta: { abrir(.crear) }, alIniciarSesion: { abrir(.entrar) }, alEmpezar: seguir
            )
            .sheet(isPresented: $entrando) {
                Acceso(modelo: acceso) {
                    modelo.hacer { $0.alEntrarConCuenta() }
                    alEntrar()
                }
            }
        } else {
            PantallaDePasos(
                estado: modelo.estado,
                alIrA: { paso in modelo.hacer { $0.irA(paso: paso) } },
                alSeguir: seguir,
                alSaltar: { modelo.hacer { $0.saltar() } },
                alTerminar: { nombre in modelo.hacer { $0.listo(nombre: nombre) } }
            )
        }
    }

    private func abrir(_ modo: ModoDeAcceso) {
        acceso.hacer { $0.abrir(modo: modo) }
        entrando = true
    }

    private func seguir() {
        withAnimation(reducirMovimiento ? nil : .default) { modelo.hacer { $0.siguiente() } }
    }
}
