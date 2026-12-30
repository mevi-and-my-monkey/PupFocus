import SwiftUI

/// Dos brincos cada 3 segundos y la cola muy rápida. Con "reducir movimiento" se queda quieto.
struct RamonCelebra: View {
    @Environment(\.accessibilityReduceMotion) private var quieto

    private struct Brinco {
        var altura = 0.0
        var ancho = 1.0
        var alto = 1.0
    }

    var body: some View {
        capas
            .aspectRatio(RamonSentado.proporcion, contentMode: .fit)
            .esRamon()
    }

    @ViewBuilder
    private var capas: some View {
        if quieto {
            ZStack {
                Image(.ramonColaCelebra).resizable()
                Image(.ramonCuerpoCelebra).resizable()
            }
        } else {
            ZStack {
                Image(.ramonColaCelebra).resizable()
                    .keyframeAnimator(initialValue: 4.0, repeating: true) { cola, grados in
                        cola.rotationEffect(.degrees(grados), anchor: UnitPoint(x: 0.69, y: 0.766))
                    } keyframes: { _ in
                        LinearKeyframe(-13, duration: 0.16, timingCurve: .easeInOut)
                        LinearKeyframe(4, duration: 0.16, timingCurve: .easeInOut)
                    }
                Image(.ramonCuerpoCelebra).resizable()
            }
            .keyframeAnimator(initialValue: Brinco(), repeating: true) { ramon, brinco in
                ramon
                    .scaleEffect(x: brinco.ancho, y: brinco.alto, anchor: .bottom)
                    .offset(y: -brinco.altura)
            } keyframes: { _ in
                KeyframeTrack(\.altura) { dosBrincos(quieto: 0, seAgacha: 0, arriba: 22, alCaer: 0) }
                KeyframeTrack(\.ancho) { dosBrincos(quieto: 1, seAgacha: 1.04, arriba: 0.98, alCaer: 1.03) }
                KeyframeTrack(\.alto) { dosBrincos(quieto: 1, seAgacha: 0.95, arriba: 1.03, alCaer: 0.97) }
            }
        }
    }

    @KeyframeTrackContentBuilder<Double>
    private func dosBrincos(
        quieto: Double, seAgacha: Double, arriba: Double, alCaer: Double
    ) -> some KeyframeTrackContent<Double> {
        LinearKeyframe(seAgacha, duration: 0.15, timingCurve: .easeInOut)
        LinearKeyframe(arriba, duration: 0.24, timingCurve: .easeInOut)
        LinearKeyframe(alCaer, duration: 0.21, timingCurve: .easeInOut)
        LinearKeyframe(seAgacha, duration: 0.15, timingCurve: .easeInOut)
        LinearKeyframe(arriba, duration: 0.24, timingCurve: .easeInOut)
        LinearKeyframe(alCaer, duration: 0.21, timingCurve: .easeInOut)
        LinearKeyframe(quieto, duration: 0.12, timingCurve: .easeInOut)
        LinearKeyframe(quieto, duration: 1.68)
    }
}

#Preview {
    RamonCelebra().padding()
}
