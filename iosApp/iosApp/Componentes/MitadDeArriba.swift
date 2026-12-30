import SwiftUI

/// Lo que se ve encima de una hoja a media altura.
struct MitadDeArriba<Contenido: View>: View {
    @ViewBuilder let contenido: () -> Contenido

    var body: some View {
        GeometryReader { pantalla in
            contenido()
                .padding(.top, pantalla.safeAreaInsets.top)
                .frame(height: (pantalla.size.height + pantalla.safeAreaInsets.top + pantalla.safeAreaInsets.bottom) / 2)
                .frame(maxWidth: .infinity)
                .ignoresSafeArea()
        }
        .background(Color(.pared).ignoresSafeArea())
        .toolbar(.hidden, for: .tabBar)
    }
}
