import SwiftUI

/// El botón ancho color durazno del panel verde.
struct BotonPrincipal: View {
    let texto: String
    let accion: () -> Void

    var body: some View {
        Button(action: accion) {
            Text(texto)
                .font(.headline)
                .frame(maxWidth: .infinity)
        }
        .buttonStyle(.borderedProminent)
        .controlSize(.extraLarge)
        .tint(Color(.durazno))
        .foregroundStyle(Color(.tinta))
    }
}
