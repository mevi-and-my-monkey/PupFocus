import SwiftUI

extension View {
    func panelInferior(esquina: CGFloat = 26, @ViewBuilder tela: () -> some View = { EmptyView() }) -> some View {
        frame(maxWidth: .infinity)
            .background {
                ZStack {
                    Color(.verde)
                    tela()
                }
                .clipShape(.rect(topLeadingRadius: esquina, topTrailingRadius: esquina))
                .ignoresSafeArea()
            }
    }
}
