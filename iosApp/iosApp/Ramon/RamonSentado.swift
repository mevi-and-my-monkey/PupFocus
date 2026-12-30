import SwiftUI

/// Ramón respira, mueve la cola y parpadea. Con "reducir movimiento" se queda quieto.
struct RamonSentado: View {
    static let proporcion: CGFloat = 596 / 1000

    @Environment(\.accessibilityReduceMotion) private var quieto
    @Environment(\.colorScheme) private var modo

    var body: some View {
        capas
            .aspectRatio(Self.proporcion, contentMode: .fit)
            .colorMultiply(modo == .dark ? Color(white: 0.9) : .white)
            .accessibilityElement()
            .accessibilityLabel("Ramón")
            .accessibilityAddTraits(.isImage)
    }

    @ViewBuilder
    private var capas: some View {
        if quieto {
            ZStack {
                Image(.ramonColaSentado).resizable()
                Image(.ramonCuerpoSentado).resizable()
            }
        } else {
            ZStack {
                Image(.ramonColaSentado).resizable()
                    .keyframeAnimator(initialValue: 4.0, repeating: true) { cola, grados in
                        cola.rotationEffect(.degrees(grados), anchor: UnitPoint(x: 0.69, y: 0.766))
                    } keyframes: { _ in
                        vaiven(de: 4, a: -13)
                    }
                Image(.ramonCuerpoSentado).resizable()
                Image(.ramonParpados).resizable()
                    .keyframeAnimator(initialValue: 0.0, repeating: true) { parpados, opacidad in
                        parpados.opacity(opacidad)
                    } keyframes: { _ in
                        LinearKeyframe(0, duration: 4.278)
                        LinearKeyframe(1, duration: 0.055)
                        LinearKeyframe(1, duration: 0.101)
                        LinearKeyframe(0, duration: 0.051)
                        LinearKeyframe(0, duration: 0.115)
                    }
            }
            .keyframeAnimator(initialValue: 0.0, repeating: true) { ramon, aire in
                ramon.scaleEffect(x: 1 + 0.008 * aire, y: 1 + 0.018 * aire, anchor: .bottom)
            } keyframes: { _ in
                vaiven(de: 0, a: 1)
            }
        }
    }

    /// Ida de 1.9 s y regreso igual: la cola del diseño, y media respiración de 3.8 s.
    /// Son cuadros clave y no `phaseAnimator` porque su animación se contagiaba al parpadeo.
    @KeyframesBuilder<Double>
    private func vaiven(de inicio: Double, a fin: Double) -> some Keyframes<Double> {
        LinearKeyframe(fin, duration: 1.9, timingCurve: .easeInOut)
        LinearKeyframe(inicio, duration: 1.9, timingCurve: .easeInOut)
    }
}

#Preview {
    RamonSentado().padding()
}
