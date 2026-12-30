import SwiftUI

extension EnvironmentValues {
    /// Lo enciende la pantalla oscura que está a la vista.
    @Entry var pideBarraClara = Binding.constant(false)
}

extension View {
    /// Pone claros la hora y los íconos de arriba mientras esta pantalla oscura de Inicio está a la vista.
    func barraClara() -> some View { modifier(PideBarraClara()) }

    /// Para toda la app. iPhone solo aclara la barra en modo noche: por eso se pide ese modo
    /// al teléfono, pero las pantallas se siguen dibujando de día o de noche como toca.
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
