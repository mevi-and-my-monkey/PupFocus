import SwiftUI

struct PantallaPermisoDeAvisos: View {
    let alAceptar: () -> Void
    let alRechazar: () -> Void

    var body: some View {
        MitadDeArriba {
            VStack(spacing: 0) {
                titulo
                RamonEnSuCirculo.saluda
            }
        }
        .hojaFija(color: Color(.verde)) { respuesta }
    }

    private var titulo: some View {
        Text("¿Te aviso cuando acabe?")
            .font(.custom("YoungSerif-Regular", size: 38, relativeTo: .largeTitle))
            .minimumScaleFactor(0.5)
            .foregroundStyle(Color(.texto))
            .accessibilityAddTraits(.isHeader)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 24)
            .padding(.top, 12)
    }

    private var respuesta: some View {
        VStack(spacing: 16) {
            ScrollView { explicacion.padding(.top, 24) }
                .scrollBounceBehavior(.basedOnSize)
            VStack(spacing: 8) {
                BotonPrincipal(texto: "Sí, avísame", accion: alAceptar)
                BotonDeTexto(texto: "Ahora no", accion: alRechazar)
            }
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 8)
    }

    private var explicacion: some View {
        VStack(alignment: .leading, spacing: 16) {
            AvisoDeMuestra()
            Text("Así puedes salir de la app sin perder la cuenta. Solo te aviso al cambiar entre sesión y descanso.")
                .font(.body)
                .fixedSize(horizontal: false, vertical: true)
                .foregroundStyle(Color(.crema))
                .padding(.horizontal, 4)
        }
    }
}

/// Así se ve el aviso. Es claro también de noche.
private struct AvisoDeMuestra: View {
    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            Image(.retratoPaliacate)
                .resizable()
                .scaledToFill()
                .frame(width: 44, height: 44, alignment: .top)
                .clipShape(.rect(cornerRadius: 12))
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                ViewThatFits(in: .horizontal) {
                    HStack(alignment: .firstTextBaseline) {
                        logro
                        Spacer()
                        hora
                    }
                    .lineLimit(1)
                    // Con letra muy grande, uno debajo del otro.
                    VStack(alignment: .leading) {
                        logro
                        hora
                    }
                }
                Text("Ramón ya se echó a descansar.").font(.subheadline)
            }
            .fixedSize(horizontal: false, vertical: true)
        }
        .foregroundStyle(Color(.tinta))
        .padding(14)
        .background(Color(.crema), in: .rect(cornerRadius: 20))
        .environment(\.colorScheme, .light)
        .accessibilityElement(children: .combine)
    }

    private var logro: some View { Text("¡Lo lograste!").font(.headline) }
    private var hora: some View { Text("ahora").font(.footnote).foregroundStyle(Color(.tenue)) }
}

#Preview("Día") {
    PantallaPermisoDeAvisos(alAceptar: {}, alRechazar: {})
}

#Preview("Noche") {
    PantallaPermisoDeAvisos(alAceptar: {}, alRechazar: {}).preferredColorScheme(.dark)
}
