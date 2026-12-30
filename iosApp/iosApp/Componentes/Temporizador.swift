import SharedLogic
import SwiftUI

struct Temporizador: View {
    let tiempo: Tiempo

    var body: some View {
        Text(tiempo.texto)
            .font(.custom("YoungSerif-Regular", size: 88, relativeTo: .largeTitle))
            .monospacedDigit()
            .lineLimit(1)
            .minimumScaleFactor(0.4)
            .accessibilityLabel(tiempo.hablado)
    }
}
