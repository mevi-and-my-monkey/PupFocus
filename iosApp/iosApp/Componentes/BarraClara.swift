import SwiftUI

extension EnvironmentValues {
    @Entry var pideBarraClara = Binding.constant(false)
}

extension View {
    func barraClara() -> some View { modifier(PideBarraClara()) }

    func conBarraClara(_ clara: Binding<Bool>, modo: ColorScheme, elegido: ColorScheme?) -> some View {
        transformEnvironment(\.colorScheme) { if clara.wrappedValue { $0 = modo } }
            .environment(\.pideBarraClara, clara)
            .preferredColorScheme(clara.wrappedValue ? .dark : elegido)
    }
}

private struct PideBarraClara: ViewModifier {
    @Environment(\.inicioALaVista) private var inicioALaVista
    @Environment(\.pideBarraClara) private var pideBarraClara

    func body(content: Content) -> some View {
        content
            .onChange(of: inicioALaVista, initial: true) { pideBarraClara.wrappedValue = inicioALaVista }
            .onDisappear { pideBarraClara.wrappedValue = false }
    }
}
