import SwiftUI

extension View {
    func hojaFija(color: Color, @ViewBuilder contenido: @escaping () -> some View) -> some View {
        modifier(HojaFija(color: color, hoja: contenido))
    }
}

extension View {
    func mediaAltura() -> some View { modifier(MediaAltura()) }
}

private struct MediaAltura: ViewModifier {
    @Environment(\.dynamicTypeSize) private var letra

    func body(content: Content) -> some View {
        content.presentationDetents(letra.isAccessibilitySize ? [.large] : [.medium, .large])
    }
}

private struct HojaFija<Hoja: View>: ViewModifier {
    let color: Color
    @ViewBuilder let hoja: () -> Hoja

    @State private var aLaVista = false

    func body(content: Content) -> some View {
        content
            .onAppear { aLaVista = true }
            .onDisappear { aLaVista = false }
            .sheet(isPresented: $aLaVista) {
                hoja()
                    .mediaAltura()
                    .presentationBackground(color)
                    .presentationBackgroundInteraction(.enabled(upThrough: .medium))
                    .presentationDragIndicator(.hidden)
                    .interactiveDismissDisabled()
            }
    }
}
