import SwiftUI

extension EnvironmentValues {
    @Entry var inicioALaVista = true
}

extension View {
    func sinPestanas() -> some View { modifier(SinPestanas()) }
}

private struct SinPestanas: ViewModifier {
    @Environment(\.inicioALaVista) private var inicioALaVista

    func body(content: Content) -> some View {
        content.toolbar(inicioALaVista ? .hidden : .automatic, for: .tabBar)
    }
}
