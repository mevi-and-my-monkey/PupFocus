import SwiftUI

extension View {
    /// Hoja a media altura que pide una respuesta: no se cierra al deslizarla y deja ver lo de atrás.
    func hojaFija(color: Color, @ViewBuilder contenido: @escaping () -> some View) -> some View {
        modifier(HojaFija(color: color, hoja: contenido))
    }
}

extension View {
    /// Media altura, como en Apple; con letra muy grande, completa, para que quepa la pregunta.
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

    /// Solo se abre con su pantalla a la vista, no encima de otra pestaña.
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
