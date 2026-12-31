import SwiftUI

struct PantallaBienvenida: View {
    let alCrearCuenta: () -> Void
    let alIniciarSesion: () -> Void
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
            VStack(spacing: 10) {
                BotonPrincipal(texto: "Crear cuenta", accion: alCrearCuenta)
                Button(action: alIniciarSesion) {
                    LetraDeBoton(texto: "Iniciar sesión").frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
                .controlSize(.extraLarge)
                .tint(Color(.crema))
                BotonDeTexto(texto: "Empezar sin cuenta", accion: alEmpezar)
            }
            .padding(.horizontal, 24)
            .padding(.top, 20)
            .padding(.bottom, 8)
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

#Preview("Día") { PantallaBienvenida(alCrearCuenta: {}, alIniciarSesion: {}, alEmpezar: {}) }
#Preview("Noche") { PantallaBienvenida(alCrearCuenta: {}, alIniciarSesion: {}, alEmpezar: {}).preferredColorScheme(.dark) }
