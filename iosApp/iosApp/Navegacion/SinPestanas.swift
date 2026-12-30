import SwiftUI

extension EnvironmentValues {
    /// Si la pestaña de Inicio es la que está a la vista.
    @Entry var inicioALaVista = true
}

extension View {
    /// Esconde las pestañas en un momento de Inicio. Si el momento llega
    /// mientras se ve otra pestaña, se quedan: ahí hacen falta para moverse.
    func sinPestanas() -> some View { modifier(SinPestanas()) }
}

private struct SinPestanas: ViewModifier {
    @Environment(\.inicioALaVista) private var inicioALaVista

    func body(content: Content) -> some View {
        content.toolbar(inicioALaVista ? .hidden : .automatic, for: .tabBar)
    }
}
