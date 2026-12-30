import SharedLogic
import SwiftUI

struct PantallaSesionCompleta: View {
    let estado: EstadoSesionCompleta
    let alSeguir: () -> Void
    let alDescansar: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            // Con letra muy grande el texto se desliza; los botones siempre quedan a la vista.
            ViewThatFits(in: .vertical) {
                texto
                ScrollView { texto }
            }
            .layoutPriority(1)
            RamonEnSuCirculo.celebra
            VStack(spacing: 8) {
                if let premio = estado.premio {
                    PremioNuevo(premio: premio).padding(.bottom, 8)
                }
                BotonPrincipal(texto: "Seguir concentrado", accion: alSeguir)
                BotonDeTexto(texto: "Tomar un descanso", accion: alDescansar)
            }
            .padding(.horizontal, 24)
            .padding(.top, 20)
            .padding(.bottom, 8)
            .panelInferior(esquina: 0)
            .layoutPriority(2)
        }
        .background(Color(.pared).ignoresSafeArea())
        .sinPestanas()
        .onAppear { AccessibilityNotification.ScreenChanged().post() }
    }

    private var texto: some View {
        VStack(spacing: 0) {
            Text("¡Sesión\ncompleta!")
                .font(.custom("YoungSerif-Regular", size: 47, relativeTo: .largeTitle))
                .lineLimit(2)
                .minimumScaleFactor(0.5)
                .foregroundStyle(Color(.texto))
                .accessibilityAddTraits(.isHeader)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, 24)
                .padding(.top, 12)
            EnQueVa(estado: estado)
        }
    }
}

/// Cuántas sesiones lleva y que el descanso ya está corriendo.
private struct EnQueVa: View {
    let estado: EstadoSesionCompleta

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(estado.avance)
            Text(estado.descanso.texto)
                .bold()
                .monospacedDigit()
                .accessibilityLabel(estado.descanso.hablado)
        }
        .foregroundStyle(Color(.texto))
        .fixedSize(horizontal: false, vertical: true)
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 24)
        .padding(.vertical, 8)
    }
}

private struct PremioNuevo: View {
    let premio: Premio

    var body: some View {
        HStack(spacing: 14) {
            Image("mini_\(premio.id)")
                .resizable()
                .scaledToFit()
                .frame(width: 40, height: 40)
                .padding(6)
                // Sobre crema se distinguen todos los objetos, como en su rincón.
                .background(Color(.crema), in: .rect(cornerRadius: 14))
                .accessibilityHidden(true)
            VStack(alignment: .leading) {
                Text("Nuevo para su rincón").font(.subheadline)
                Text(premio.nombre).font(.title3.bold())
            }
            .fixedSize(horizontal: false, vertical: true)
            Spacer(minLength: 0)
        }
        .foregroundStyle(Color(.crema))
        .accessibilityElement(children: .combine)
    }
}

#Preview("Con premio") {
    PantallaSesionCompleta(
        estado: EstadoSesionCompleta(
            avance: "Terminaste la sesión 2 de 4", descanso: TiempoKt.tiempoDe(faltanMs: 300_000),
            premio: Premio(id: "lampara", nombre: "Lámpara cálida")
        ),
        alSeguir: {}, alDescansar: {}
    )
}

#Preview("Sin premio, noche") {
    PantallaSesionCompleta(
        estado: EstadoSesionCompleta(
            avance: "Terminaste las 4 sesiones", descanso: TiempoKt.tiempoDe(faltanMs: 900_000), premio: nil
        ),
        alSeguir: {}, alDescansar: {}
    )
    .preferredColorScheme(.dark)
}
