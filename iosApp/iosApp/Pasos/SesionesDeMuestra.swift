import SharedLogic
import SwiftUI

/// Un ciclo completo: cada renglón es una sesión con su descanso.
struct SesionesDeMuestra: View {
    let tramos: [SesionDeMuestra]

    private let separacion: CGFloat = 5

    var body: some View {
        VStack(spacing: separacion) {
            ForEach(Array(tramos.enumerated()), id: \.offset) { _, tramo in
                GeometryReader { renglon in
                    // El descanso largo ocupa más, como en el diseño.
                    let descanso = renglon.size.width * (tramo.esLargo ? 0.37 : 0.23)
                    HStack(spacing: separacion) {
                        bloque(tramo.foco, Color(.naranja))
                        bloque(tramo.descanso, Color(fijo: tramo.esLargo ? 0x6FA892 : 0xA9D2C1)).frame(width: descanso)
                    }
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(tramo.hablado)
            }
        }
        // Crece con la pantalla, pero no tanto que deje de parecer una lista.
        .frame(maxHeight: 320)
        .padding(.horizontal, 24)
        .padding(.bottom, 14)
        .frame(maxHeight: .infinity, alignment: .bottom)
    }

    private func bloque(_ texto: String, _ color: Color) -> some View {
        Text(texto)
            .font(.subheadline.bold())
            .lineLimit(1)
            .minimumScaleFactor(0.4)
            .foregroundStyle(Color(.tinta))
            .padding(4)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(color, in: .rect(cornerRadius: 10))
    }
}
