import SwiftUI

struct BotonPrincipal: View {
    let texto: String
    var color = Color(.durazno)
    var letra = Color(.tinta)
    let accion: () -> Void

    var body: some View {
        Button(action: accion) {
            LetraDeBoton(texto: texto).frame(maxWidth: .infinity)
        }
        .buttonStyle(.borderedProminent)
        .controlSize(.extraLarge)
        .tint(color)
        .foregroundStyle(letra)
    }
}

struct BotonDeTexto: View {
    let texto: String
    var color = Color(.crema)
    let accion: () -> Void

    var body: some View {
        Button(action: accion) { LetraDeBoton(texto: texto) }
            .controlSize(.large)
            .buttonStyle(.borderless)
            .tint(color)
            .foregroundStyle(color)
            .frame(minHeight: 44)
    }
}

struct LetraDeBoton: View {
    let texto: String

    var body: some View {
        Text(texto)
            .font(.headline)
            .lineLimit(1)
            .minimumScaleFactor(0.5)
    }
}
