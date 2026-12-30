import SwiftUI

struct PantallaPermisoDeAvisos: View {
    let alAceptar: () -> Void
    let alRechazar: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            ViewThatFits(in: .vertical) {
                VStack(spacing: 0) {
                    titulo
                    RamonEnSuCirculo().frame(minHeight: 100)
                }
                titulo
                // Con letra muy grande el título se desliza.
                ScrollView { titulo }
            }
            .frame(maxHeight: .infinity, alignment: .top)
            respuesta
        }
        .background(Color(.pared).ignoresSafeArea())
        .toolbar(.hidden, for: .tabBar)
    }

    private var titulo: some View {
        Text("¿Te aviso cuando acabe?")
            .font(.custom("YoungSerif-Regular", size: 38, relativeTo: .largeTitle))
            .fixedSize(horizontal: false, vertical: true)
            .foregroundStyle(Color(.texto))
            .accessibilityAddTraits(.isHeader)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 24)
            .padding(.top, 12)
    }

    private var respuesta: some View {
        VStack(spacing: 16) {
            ViewThatFits(in: .vertical) {
                explicacion
                ScrollView { explicacion }
            }
            VStack(spacing: 8) {
                BotonPrincipal(texto: "Sí, avísame", accion: alAceptar)
                Button("Ahora no", action: alRechazar)
                    .font(.headline)
                    .controlSize(.large)
                    .buttonStyle(.borderless)
                    .tint(Color(.crema))
                    .frame(minHeight: 44)
            }
        }
        .padding(.horizontal, 20)
        .padding(.top, 20)
        .padding(.bottom, 8)
        .panelInferior()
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

/// Medidas del diseño desde el centro de abajo; con menos espacio, todo se encoge.
private struct RamonEnSuCirculo: View {
    private let alto: CGFloat = 246

    var body: some View {
        GeometryReader { espacio in
            let escala = min(1, espacio.size.height / alto)
            ZStack(alignment: .bottom) {
                Circle()
                    .fill(Color(.halo))
                    .frame(width: 242 * escala, height: 242 * escala)
                    .offset(y: 23 * escala)
                RamonSaluda()
                    .frame(width: 202 * escala, height: 202 * escala / RamonSentado.proporcion)
                    .offset(x: 13 * escala, y: 57 * escala)
            }
            .frame(width: espacio.size.width, height: espacio.size.height, alignment: .bottom)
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
