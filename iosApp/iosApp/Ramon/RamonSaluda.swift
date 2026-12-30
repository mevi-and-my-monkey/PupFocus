import SwiftUI

/// Ramón saluda meciéndose. Con "reducir movimiento" se queda quieto.
struct RamonSaluda: View {
    @Environment(\.accessibilityReduceMotion) private var quieto
    @Environment(\.colorScheme) private var modo

    var body: some View {
        ramon
            .aspectRatio(RamonSentado.proporcion, contentMode: .fit)
            .colorMultiply(modo == .dark ? Color(white: 0.9) : .white)
            .accessibilityElement()
            .accessibilityLabel("Ramón")
            .accessibilityAddTraits(.isImage)
    }

    @ViewBuilder
    private var ramon: some View {
        if quieto {
            Image(.ramonSaluda).resizable()
        } else {
            Image(.ramonSaluda).resizable()
                .keyframeAnimator(initialValue: 0.0, repeating: true) { ramon, grados in
                    ramon.rotationEffect(.degrees(grados), anchor: .bottom)
                } keyframes: { _ in
                    LinearKeyframe(0, duration: 0.9)
                    LinearKeyframe(-6, duration: 0.54, timingCurve: .easeInOut)
                    LinearKeyframe(-6, duration: 0.63)
                    LinearKeyframe(5, duration: 0.54, timingCurve: .easeInOut)
                    LinearKeyframe(5, duration: 0.54)
                    LinearKeyframe(0, duration: 0.45, timingCurve: .easeInOut)
                    LinearKeyframe(0, duration: 0.9)
                }
        }
    }
}

#Preview {
    RamonSaluda().padding()
}
