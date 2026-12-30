import SharedLogic
import SwiftUI

struct PantallaAjustes<Cuenta: View>: View {
    let estado: EstadoAjustes
    let cuenta: any EstadoCuenta
    let alEntrar: () -> Void
    /// Lo que se abre al tocar la cuenta.
    let tuCuenta: Cuenta
    let alRestar: (Medida) -> Void
    let alSumar: (Medida) -> Void
    let alEmpezarSolo: (Bool) -> Void
    let alLadrar: (Bool) -> Void
    let alAvisar: (Bool) -> Void
    let alPonerModoNoche: (Bool) -> Void

    var body: some View {
        Form {
            SeccionDeCuenta(estado: cuenta, alEntrar: alEntrar, destino: tuCuenta)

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

/// La invitación a entrar o, con la sesión iniciada, el renglón que lleva a Tu cuenta.
private struct SeccionDeCuenta<Destino: View>: View {
    let estado: any EstadoCuenta
    let alEntrar: () -> Void
    let destino: Destino

    var body: some View {
        if let cuenta = estado as? ConCuenta {
            Section { NavigationLink { destino } label: { QuienTieneLaCuenta(estado: cuenta) } }
                .listRowBackground(Color(.hoja))
        } else {
            let cuenta = estado as? SinCuenta
            Section {
                VStack(alignment: .leading, spacing: 12) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Estás sin cuenta").font(.headline)
                        Text(cuenta?.texto ?? "").font(.subheadline)
                    }
                    .foregroundStyle(Color(.crema))
                    .accessibilityElement(children: .combine)
                    BotonPrincipal(texto: "Iniciar sesión o crear cuenta", accion: alEntrar)
                }
                .padding(.vertical, 6)
            }
            .listRowBackground(Color(.verde))
        }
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
            cuenta: SinCuenta(texto: "Tu avance vive solo en este teléfono."), alEntrar: {}, tuCuenta: EmptyView(),
            alRestar: { _ in }, alSumar: { _ in }, alEmpezarSolo: { _ in }, alLadrar: { _ in }, alAvisar: { _ in },
            alPonerModoNoche: { _ in }
        )
    }
}
