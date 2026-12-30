import SwiftUI

extension View {
    /// Lo que dicen los lectores de pantalla y su luz de noche.
    func esRamon() -> some View { modifier(EsRamon()) }
}

private struct EsRamon: ViewModifier {
    @Environment(\.colorScheme) private var modo

    func body(content: Content) -> some View {
        content
            .colorMultiply(modo == .dark ? Color(white: 0.9) : .white)
            .accessibilityElement()
            .accessibilityLabel("Ramón")
            .accessibilityAddTraits(.isImage)
    }
}
