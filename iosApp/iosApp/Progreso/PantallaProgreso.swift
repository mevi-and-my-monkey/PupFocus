import SharedLogic
import SwiftUI

struct PantallaProgreso<Historial: View>: View {
    let estado: ProgresoConSesiones
    @ViewBuilder let historial: () -> Historial

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("\(Text(estado.racha).bold()) de racha y \(Text(estado.tiempo).bold()) esta semana")
                RepisaDeLaSemana(semana: estado.semana)
                HStack {
                    Text("Sus retratos")
                    Spacer()
                    Text(estado.cuantos)
                }
                .font(.headline)
                .accessibilityElement(children: .combine)
                .accessibilityAddTraits(.isHeader)
                .padding(.top, 8)
                Retratos(ganados: estado.retratos, faltan: estado.faltan)
                NavigationLink("Ver historial", destination: historial)
                    .buttonStyle(.bordered)
                    .controlSize(.large)
                    .fontWeight(.semibold)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
            }
            .padding(.horizontal, 20)
        }
        .foregroundStyle(Color(.texto))
        .background(Color(.pared).ignoresSafeArea())
    }
}

/// Primero los ganados y después sus huecos.
private struct Retratos: View {
    let ganados: [RetratoGanado]
    let faltan: [RetratoPendiente]

    private let columnas = Array(repeating: GridItem(.flexible(), spacing: 9), count: 3)

    var body: some View {
        LazyVGrid(columns: columnas, spacing: 9) {
            ForEach(ganados, id: \.id) { retrato in
                Color.clear
                    .aspectRatio(0.7, contentMode: .fit)
                    .overlay { Image("retrato_\(retrato.id)").resizable().scaledToFill() }
                    .clipped()
                    .padding(7)
                    .background(retrato.marco)
                    .accessibilityElement()
                    .accessibilityLabel(retrato.descripcion)
                    .accessibilityAddTraits(.isImage)
            }
            ForEach(faltan, id: \.hablado) { retrato in
                Color.clear
                    .aspectRatio(0.7, contentMode: .fit)
                    .padding(7)
                    .overlay {
                        Text("\(retrato.meta)\n\(retrato.cuanto)")
                            .font(.subheadline)
                            .multilineTextAlignment(.center)
                            .lineLimit(2)
                            .minimumScaleFactor(0.4)
                            .padding(8)
                            .accessibilityLabel(retrato.hablado)
                    }
                    .overlay {
                        Rectangle().strokeBorder(Color(.tenue), style: StrokeStyle(lineWidth: 3, dash: [6, 4]))
                    }
            }
        }
    }
}

private extension RetratoGanado {
    var marco: Color {
        switch id {
        case "gorro": Color(fijo: 0x894B2A)
        case "corbata": Color(fijo: 0x2B1D18)
        case "risa": Color(fijo: 0xC96A2B)
        case "paliacate": Color(fijo: 0x2F7566)
        case "dormido": Color(fijo: 0x792A39)
        // El diseño no muestra el de los lentes.
        default: Color(fijo: 0x2B4A78)
        }
    }
}
