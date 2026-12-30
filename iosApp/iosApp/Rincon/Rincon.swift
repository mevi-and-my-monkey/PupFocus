import SharedLogic
import SwiftUI

/// Los lugares de la casa y, desde la sala, la ropa.
struct Rincon: View {
    let rincon: Modelo<PresentadorRincon, EstadoRincon>
    let ropa: Modelo<PresentadorRopa, EstadoRopa>

    @State private var vistiendo = false

    var body: some View {
        NavigationStack {
            PantallaRincon(
                estado: rincon.estado,
                alTocar: { objeto in rincon.hacer { $0.ponerOQuitar(objeto: objeto) } },
                alIrAlAnterior: { rincon.hacer { $0.irAlAnterior() } },
                alIrAlSiguiente: { rincon.hacer { $0.irAlSiguiente() } },
                alVestir: { vistiendo = true }
            )
            .navigationDestination(isPresented: $vistiendo) {
                PantallaRopa(estado: ropa.estado) { prenda in ropa.hacer { $0.ponerOQuitar(prenda: prenda) } }
            }
        }
        .tint(Color(.texto))
    }
}
