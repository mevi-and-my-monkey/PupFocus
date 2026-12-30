import SwiftUI

extension View {
    /// Panel verde con esquinas redondas que sigue debajo del menú.
    func panelInferior(@ViewBuilder tela: () -> some View = { EmptyView() }) -> some View {
        frame(maxWidth: .infinity)
            .background {
                ZStack {
                    Color(.verde)
                    tela()
                }
                .clipShape(.rect(topLeadingRadius: 26, topTrailingRadius: 26))
                .ignoresSafeArea()
            }
    }
}
