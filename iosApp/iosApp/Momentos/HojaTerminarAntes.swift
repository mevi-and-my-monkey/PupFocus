import SwiftUI

/// Se abre con "Saltar" en Concentración. Cerrarla es igual a "Seguir concentrado".
struct HojaTerminarAntes: View {
    let explicacion: String
    let alPausar: () -> Void
    let alTerminar: () -> Void

    @Environment(\.dismiss) private var cerrar

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("¿Terminamos antes?")
                    .font(.custom("YoungSerif-Regular", size: 31, relativeTo: .title))
                    // Más grande partiría las palabras.
                    .dynamicTypeSize(...DynamicTypeSize.accessibility2)
                    .accessibilityAddTraits(.isHeader)
                Text(explicacion)
                VStack(spacing: 12) {
                    BotonPrincipal(texto: "Seguir concentrado", color: Color(.accion), letra: .white) { cerrar() }
                    Button {
                        cerrar()
                        alPausar()
                    } label: {
                        LetraDeBoton(texto: "Pausar 5 minutos").frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .controlSize(.extraLarge)
                    .tint(Color(.texto))
                    BotonDeTexto(texto: "Terminar la sesión", color: Color(.alerta)) {
                        cerrar()
                        alTerminar()
                    }
                }
                .padding(.top, 8)
            }
            .fixedSize(horizontal: false, vertical: true)
            .foregroundStyle(Color(.texto))
            .padding(24)
            .padding(.top, 8)
        }
        .scrollBounceBehavior(.basedOnSize)
        .mediaAltura()
        .presentationBackground(Color(.hoja))
        .presentationDragIndicator(.visible)
    }
}

#Preview {
    Color(.pared).sheet(isPresented: .constant(true)) {
        HojaTerminarAntes(
            explicacion: "Te faltan 18 minutos. Ramón puede esperarte si necesitas una pausa.",
            alPausar: {}, alTerminar: {}
        )
    }
}
