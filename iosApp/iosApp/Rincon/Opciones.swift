import SharedLogic
import SwiftUI

/// Los objetos de un lugar o la ropa. siluetas dice si se ve la forma de lo que falta por ganar.
struct Opciones: View {
    let titulo: String
    let opciones: [Opcion]
    let siluetas: Bool
    let alTocar: (String) -> Void

    @Environment(\.dynamicTypeSize) private var letra

    private var columnas: [GridItem] {
        Array(repeating: GridItem(.flexible(), spacing: 8), count: letra.isAccessibilitySize ? 2 : 3)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(titulo).font(.subheadline.weight(.medium)).foregroundStyle(Color(.crema))
            LazyVGrid(columns: columnas, spacing: 8) {
                ForEach(opciones, id: \.id) { opcion in
                    if opcion.falta == nil {
                        Toggle(isOn: Binding(get: { opcion.puesto }, set: { _ in alTocar(opcion.id) })) {
                            Text(opcion.nombre)
                        }
                        .toggleStyle(Ganada(opcion: opcion))
                    } else {
                        PorGanar(opcion: opcion, silueta: siluetas)
                    }
                }
            }
        }
        .padding(.horizontal, 18)
        .padding(.top, 14)
        .padding(.bottom, 12)
    }
}

private let esquina: CGFloat = 14

private struct Ganada: ToggleStyle {
    let opcion: Opcion

    func makeBody(configuration: Configuration) -> some View {
        Button { configuration.isOn.toggle() } label: {
            Casilla {
                Miniatura(opcion: opcion)
                configuration.label.modifier(Nombre())
            }
            .foregroundStyle(Color(.tinta))
            .background(configuration.isOn ? Color(.crema) : Color(fijo: 0xB8CCBC), in: .rect(cornerRadius: esquina))
            .overlay {
                if configuration.isOn {
                    RoundedRectangle(cornerRadius: esquina).strokeBorder(Color(.naranja), lineWidth: 3)
                }
            }
        }
        .buttonStyle(.plain)
        .sensoryFeedback(.selection, trigger: configuration.isOn)
    }
}

private struct PorGanar: View {
    let opcion: Opcion
    let silueta: Bool

    private let color = Color(fijo: 0xA8C2A0)

    var body: some View {
        Casilla {
            if silueta { Miniatura(opcion: opcion, alto: 20).foregroundStyle(color) }
            Text(opcion.nombre).modifier(Nombre())
            Text(opcion.falta ?? "").font(.footnote).lineLimit(1).minimumScaleFactor(0.5)
        }
        .foregroundStyle(Color(.crema))
        .overlay {
            RoundedRectangle(cornerRadius: esquina)
                .strokeBorder(color, style: StrokeStyle(lineWidth: 2, dash: [6, 4]))
        }
        .accessibilityElement(children: .combine)
    }
}

private struct Casilla<Contenido: View>: View {
    @ViewBuilder let contenido: () -> Contenido

    var body: some View {
        VStack(spacing: 1, content: contenido)
            .padding(.horizontal, 6)
            .padding(.vertical, 5)
            .frame(maxWidth: .infinity, minHeight: 72)
            .contentShape(.rect)
    }
}

private struct Nombre: ViewModifier {
    func body(content: Content) -> some View {
        content.font(.subheadline.bold()).lineLimit(1).minimumScaleFactor(0.5)
    }
}

private struct Miniatura: View {
    let opcion: Opcion
    var alto: CGFloat = 40

    var body: some View {
        // La imagen es cuadrada: la de un dibujo ancho sale de la casilla solo con su parte vacía.
        let lado = opcion.esAncha ? alto * 1.4 : alto
        Image("mini_\(opcion.id)")
            .renderingMode(opcion.falta == nil ? .original : .template)
            .resizable()
            .frame(width: lado, height: lado)
            .frame(height: alto)
            .accessibilityHidden(true)
    }
}
