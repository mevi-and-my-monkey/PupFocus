import SwiftUI

/// El primer día, sin ninguna sesión.
struct PantallaProgresoVacio: View {
    let alEmpezar: () -> Void

    @Environment(\.dynamicTypeSize) private var letra

    var body: some View {
        Group {
            // Con letra muy grande no cabe en la pantalla: se desliza.
            if letra.isAccessibilitySize { ScrollView { contenido } } else { contenido }
        }
        .background(Color(.pared).ignoresSafeArea())
    }

    private var contenido: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 18) {
                Text("Aquí todavía no hay nada, y está bien.").fixedSize(horizontal: false, vertical: true)
                RepisaVacia()
            }
            .foregroundStyle(Color(.texto))
            .padding(.horizontal, 20)
            GeometryReader { espacio in
                // Lo que asoma Ramón en el diseño: con menos espacio se encoge.
                let escala = max(0, min(1, espacio.size.height / 212))
                RamonSaluda()
                    .frame(width: 172 * escala, height: 172 * escala / RamonSentado.proporcion)
                    .offset(y: 76 * escala)
                    .frame(width: espacio.size.width, height: espacio.size.height, alignment: .bottom)
            }
            .frame(minHeight: letra.isAccessibilitySize ? 212 : nil)
            VStack(spacing: 14) {
                Text("Tu primera sesión pone el primer libro en la repisa y el tapete en la sala.")
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
                    .foregroundStyle(Color(.crema))
                BotonPrincipal(texto: "Empezar la primera", accion: alEmpezar)
            }
            .padding(.horizontal, 24)
            .padding(.top, 20)
            .padding(.bottom, 16)
            .panelInferior()
        }
    }
}

#Preview {
    NavigationStack { PantallaProgresoVacio {}.navigationTitle("Tu progreso") }
}
