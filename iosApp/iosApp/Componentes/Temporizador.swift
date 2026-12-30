import SharedLogic
import SwiftUI

struct Temporizador: View {
    let tiempo: Tiempo

    var body: some View {
        Text(tiempo.texto)
            .font(.custom("YoungSerif-Regular", size: 88, relativeTo: .largeTitle))
            // Números del mismo ancho, para que el reloj no brinque al cambiar.
            .monospacedDigit()
            .lineLimit(1)
            .minimumScaleFactor(0.4)
            .accessibilityLabel(tiempo.hablado)
    }
}
