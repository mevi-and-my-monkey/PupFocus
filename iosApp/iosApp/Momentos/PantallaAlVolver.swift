import SharedLogic
import SwiftUI

struct PantallaAlVolver: View {
    let estado: EstadoAlVolver
    let alMarcar: (String) -> Void
    let alContar: () -> Void

    var body: some View {
        MitadDeArriba { RamonEnSuCirculo.alVolver }
            .hojaFija(color: Color(.hoja)) { pregunta }
    }

    private var pregunta: some View {
        VStack(spacing: 12) {
            ScrollView {
                VStack(alignment: .leading, spacing: 10) {
                    Text("¡Volviste!\n¿Estuviste concentrado?")
                        .font(.custom("YoungSerif-Regular", size: 28, relativeTo: .title))
                        // Más grande partiría las palabras.
                        .dynamicTypeSize(...DynamicTypeSize.accessibility2)
                        .accessibilityAddTraits(.isHeader)
                    Text(estado.explicacion)
                    VStack(spacing: 0) {
                        Divider().overlay(Color(.raya))
                        ForEach(estado.sesiones, id: \.id) { sesion in
                            Sesion(sesion: sesion) { alMarcar(sesion.id) }
                            Divider().overlay(Color(.raya))
                        }
                    }
                }
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 24)
            }
            .scrollBounceBehavior(.basedOnSize)
            BotonPrincipal(texto: estado.boton, color: Color(.accion), letra: .white, accion: alContar)
            Text("Tu racha sigue igual.").font(.subheadline)
        }
        .foregroundStyle(Color(.texto))
        .padding(.horizontal, 24)
        .padding(.bottom, 8)
    }
}

private struct Sesion: View {
    let sesion: SesionPorConfirmar
    let alTocar: () -> Void

    var body: some View {
        Toggle(isOn: Binding(get: { sesion.marcada }, set: { _ in alTocar() })) {
            ViewThatFits(in: .horizontal) {
                HStack {
                    datos
                    Spacer()
                    duracion
                }
                VStack(alignment: .leading) {
                    datos
                    duracion
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .toggleStyle(Marca())
    }

    private var datos: some View {
        VStack(alignment: .leading) {
            Text(sesion.actividad).font(.headline)
            Text("\(horaLocal(sesion.inicio)) a \(horaLocal(sesion.fin))").font(.subheadline)
        }
    }

    private var duracion: some View { Text(sesion.duracion).font(.headline) }
}

/// El círculo con palomita que usa Apple para elegir de una lista.
private struct Marca: ToggleStyle {
    func makeBody(configuration: Configuration) -> some View {
        Button { configuration.isOn.toggle() } label: {
            HStack(spacing: 12) {
                Image(systemName: configuration.isOn ? "checkmark.circle.fill" : "circle")
                    .font(.title2)
                    .foregroundStyle(configuration.isOn ? Color(.accion) : Color(.tenue))
                configuration.label
            }
            .padding(.vertical, 8)
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    PantallaAlVolver(
        estado: EstadoAlVolver(
            explicacion: "Pasaron dos sesiones. Marca las que sí hiciste.",
            sesiones: [true, false].enumerated().map { i, marcada in
                SesionPorConfirmar(
                    id: "\(i)", actividad: "Estudiar", inicio: 0, fin: 1_500_000, duracion: "25 min", marcada: marcada
                )
            },
            boton: "Contar una"
        ),
        alMarcar: { _ in }, alContar: {}
    )
}
