import SwiftUI

/// "Crear cuenta" e "Iniciar sesión" llegan en la fase 8.
struct PantallaBienvenida: View {
    let alEmpezar: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 4) {
                TituloDePaso(texto: "PupFocus", tamano: 47)
                Text("Concéntrate con Ramón a tu lado.")
                    .foregroundStyle(Color(.texto))
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(.horizontal, 24)
            .padding(.top, 12)
            RamonEnSuCirculo.bienvenida.padding(.top, 12)
            BotonPrincipal(texto: "Empezar sin cuenta", accion: alEmpezar)
                .padding(.horizontal, 24)
                .padding(.top, 20)
                .padding(.bottom, 16)
                .panelInferior()
        }
        .background(Color(.pared).ignoresSafeArea())
    }
}

struct TituloDePaso: View {
    let texto: String
    let tamano: CGFloat

    var body: some View {
        Text(texto)
            .font(.custom("YoungSerif-Regular", size: tamano, relativeTo: .largeTitle))
            .minimumScaleFactor(0.5)
            .foregroundStyle(Color(.texto))
            .accessibilityAddTraits(.isHeader)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

#Preview("Día") { PantallaBienvenida {} }
#Preview("Noche") { PantallaBienvenida {}.preferredColorScheme(.dark) }
