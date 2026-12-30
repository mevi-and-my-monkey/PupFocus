import SharedLogic
import SwiftUI

struct PantallaAjustes: View {
    let estado: EstadoAjustes
    let alRestar: (Medida) -> Void
    let alSumar: (Medida) -> Void
    let alEmpezarSolo: (Bool) -> Void
    let alLadrar: (Bool) -> Void
    let alAvisar: (Bool) -> Void
    let alPonerModoNoche: (Bool) -> Void

    var body: some View {
        Form {
            // El botón para entrar llega con la cuenta, en la fase 8.
            Section {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Estás sin cuenta").font(.headline)
                    Text("Tu avance vive solo en este teléfono.").font(.subheadline)
                }
                .foregroundStyle(Color(.crema))
                .padding(.vertical, 6)
                .accessibilityElement(children: .combine)
            }
            .listRowBackground(Color(.verde))

            Section {
                ForEach(estado.medidas, id: \.medida) { medida in
                    Contador(medida: medida, alRestar: { alRestar(medida.medida) }, alSumar: { alSumar(medida.medida) })
                }
            }
            .listRowBackground(Color(.hoja))

            Section {
                Toggle("Empezar automáticamente", isOn: Binding(get: { estado.empiezaSolo }, set: alEmpezarSolo))
                Toggle("Ladridos suaves", isOn: Binding(get: { estado.ladridos }, set: alLadrar))
                Toggle("Notificaciones", isOn: Binding(get: { estado.avisos }, set: alAvisar))
                Toggle("Modo noche", isOn: Binding(get: { estado.modoNoche }, set: alPonerModoNoche))
            }
            .tint(Color(.interruptorSi))
            .listRowBackground(Color(.hoja))
        }
        .foregroundStyle(Color(.texto))
        .scrollContentBackground(.hidden)
        .background(Color(.pared).ignoresSafeArea())
        .navigationTitle("Ajustes")
    }
}

private struct Contador: View {
    let medida: MedidaAjustable
    let alRestar: () -> Void
    let alSumar: () -> Void

    @Environment(\.dynamicTypeSize) private var letra

    var body: some View {
        // Sin acción, el botón se ve apagado: ya llegó al límite.
        Stepper(
            onIncrement: medida.puedeSumar ? alSumar : nil,
            onDecrement: medida.puedeRestar ? alRestar : nil
        ) {
            let acomodo = letra.isAccessibilitySize
                ? AnyLayout(VStackLayout(alignment: .leading)) : AnyLayout(HStackLayout())
            acomodo {
                Text(medida.nombre)
                if !letra.isAccessibilitySize { Spacer() }
                Text(medida.texto).bold().monospacedDigit().accessibilityHidden(true)
            }
        }
        .accessibilityValue(medida.hablado)
    }
}

#Preview {
    NavigationStack {
        PantallaAjustes(
            estado: EstadoAjustes(
                medidas: [
                    MedidaAjustable(
                        medida: .foco, nombre: "Concentración", texto: "25 min", hablado: "25 minutos",
                        puedeRestar: true, puedeSumar: true
                    ),
                ],
                empiezaSolo: true, ladridos: true, avisos: false, modoNoche: false, sigueAlTelefono: true
            ),
            alRestar: { _ in }, alSumar: { _ in }, alEmpezarSolo: { _ in }, alLadrar: { _ in }, alAvisar: { _ in },
            alPonerModoNoche: { _ in }
        )
    }
}
