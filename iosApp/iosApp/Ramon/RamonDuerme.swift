import SwiftUI

/// Ramón dormido, respirando despacio. Con "reducir movimiento" se queda quieto.
struct RamonDuerme: View {
    static let proporcion: CGFloat = 1000 / 687

    var body: some View {
        Image(.ramonDuerme).resizable()
            .modifier(RespiraDormido(anclaje: .bottom))
            .aspectRatio(Self.proporcion, contentMode: .fit)
            .esRamon()
    }
}

/// El mismo, en su cama gris y con cobija. Es la escena de la recámara, de 320 × 336, recortada a la cama.
struct RamonEnSuCama: View {
    static let tamano = CGSize(width: 320, height: 144)

    var body: some View {
        ZStack(alignment: .topLeading) {
            Image(.objetoCamagris).resizable()
            // La cobija sube y baja con él.
            ZStack(alignment: .topLeading) {
                Image(.ramonDuerme).resizable()
                    .frame(width: 196, height: 196 / RamonDuerme.proporcion)
                    .offset(x: 62, y: 158)
                Image(.objetoCobija).resizable()
            }
            .modifier(RespiraDormido(anclaje: UnitPoint(x: 0.5, y: 0.87)))
        }
        .frame(width: 320, height: 336)
        .offset(y: -75)
        .frame(width: Self.tamano.width, height: Self.tamano.height)
        .esRamon()
    }
}

/// Crece 3 % de alto y regresa, en 4.8 segundos.
private struct RespiraDormido: ViewModifier {
    let anclaje: UnitPoint

    @Environment(\.accessibilityReduceMotion) private var quieto

    func body(content: Content) -> some View {
        if quieto {
            content
        } else {
            content.keyframeAnimator(initialValue: 0.0, repeating: true) { ramon, aire in
                ramon.scaleEffect(x: 1 + 0.012 * aire, y: 1 + 0.03 * aire, anchor: anclaje)
            } keyframes: { _ in
                LinearKeyframe(1, duration: 2.4, timingCurve: .easeInOut)
                LinearKeyframe(0, duration: 2.4, timingCurve: .easeInOut)
            }
        }
    }
}

#Preview {
    VStack { RamonDuerme(); RamonEnSuCama() }.background(Color(.verde))
}
