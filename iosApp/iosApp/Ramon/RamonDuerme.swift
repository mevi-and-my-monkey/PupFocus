import SwiftUI

/// Ramón dormido, respirando despacio. Con "reducir movimiento" se queda quieto.
struct RamonDuerme: View {
    static let proporcion: CGFloat = 1000 / 687

    /// Es false cuando lo mueve su escena, para que suba junto con la cobija.
    var respira = true

    var body: some View {
        Image(.ramonDuerme).resizable()
            .respiraDormido(respira ? .bottom : nil)
            .aspectRatio(Self.proporcion, contentMode: .fit)
            .esRamon()
    }
}

/// El mismo, en su cama gris y con cobija. Es la escena de la recámara, de 320 × 336, recortada a la cama.
struct RamonEnSuCama: View {
    static let tamano = CGSize(width: 320, height: 144)

    var body: some View {
        ZStack(alignment: .topLeading) {
            Image(decorative: "objeto_camagris").resizable()
            // La cobija sube y baja con él.
            ZStack(alignment: .topLeading) {
                RamonDuerme(respira: false)
                    .frame(width: 196, height: 196 / RamonDuerme.proporcion)
                    .offset(x: 62, y: 158)
                Image(decorative: "objeto_cobija").resizable()
            }
            .respiraDormido(.enSuCama)
        }
        .frame(width: 320, height: 336)
        .offset(y: -75)
        .frame(width: Self.tamano.width, height: Self.tamano.height)
    }
}

extension UnitPoint {
    /// Donde Ramón toca la cama, en la escena de la recámara.
    static let enSuCama = UnitPoint(x: 0.5, y: 0.87)
}

extension View {
    /// Sin apoyo se queda quieto.
    @ViewBuilder
    func respiraDormido(_ apoyo: UnitPoint?) -> some View {
        if let apoyo { modifier(RespiraDormido(anclaje: apoyo)) } else { self }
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
