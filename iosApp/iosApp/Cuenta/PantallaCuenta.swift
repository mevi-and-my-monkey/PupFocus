import SharedLogic
import SwiftUI

struct PantallaCuenta: View {
    let estado: ConCuenta
    let alReintentar: () -> Void
    let alCerrarSesion: () -> Void
    let alBorrar: () -> Void

    @State private var confirmando = false

    var body: some View {
        Form {
            Section { QuienTieneLaCuenta(estado: estado) }.listRowBackground(Color(.hoja))

            Section { copia }.listRowBackground(estado.copia.guardada ? Color(.verde) : Color(.hoja))

            Section {
                ForEach(estado.datos, id: \.nombre) { dato in
                    LabeledContent(dato.nombre) { Text(dato.valor).bold().foregroundStyle(Color(.texto)) }
                        .accessibilityElement(children: .ignore)
                        .accessibilityLabel(dato.nombre)
                        .accessibilityValue(dato.hablado)
                }
            }
            .listRowBackground(Color(.hoja))

            if !estado.copia.sinInternet {
                Section {
                    Button("Cerrar sesión", action: alCerrarSesion).tint(Color(.texto))
                    Button(estado.borrando ? "Borrando tu cuenta" : "Borrar mi cuenta", role: .destructive) {
                        confirmando = true
                    }
                    .tint(Color(.alerta))
                    .foregroundStyle(Color(.alerta))
                    .confirmationDialog("¿Borrar tu cuenta?", isPresented: $confirmando, titleVisibility: .visible) {
                        Button("Borrar para siempre", role: .destructive, action: alBorrar)
                        Button("Conservar mi cuenta", role: .cancel) {}
                    } message: {
                        Text("Se borran tu racha, tus horas y todo lo que ganó Ramón. No se puede recuperar.")
                    }
                } header: {
                    // Arriba de los botones: abajo lo taparía la barra de pestañas.
                    if let problema = estado.problema {
                        Text(problema).font(.subheadline.bold()).foregroundStyle(Color(.alerta)).textCase(nil)
                    }
                }
                .disabled(estado.borrando)
                .listRowBackground(Color(.hoja))
            }
        }
        .foregroundStyle(Color(.texto))
        .scrollContentBackground(.hidden)
        .background(Color(.pared).ignoresSafeArea())
        .navigationTitle("Tu cuenta")
        .onChange(of: estado.problema) {
            if let problema = estado.problema { AccessibilityNotification.Announcement(problema).post() }
        }
    }

    @ViewBuilder
    private var copia: some View {
        let hora = estado.copia.momento.map { ", " + horaLocal($0.int64Value) } ?? ""
        VStack(alignment: .leading, spacing: 2) {
            Text(estado.copia.titulo).font(.headline)
            Text(estado.copia.detalle + hora).font(.subheadline)
        }
        .foregroundStyle(estado.copia.guardada ? Color(.crema) : Color(.texto))
        .padding(.vertical, 6)
        .accessibilityElement(children: .combine)
        if estado.copia.puedeReintentar {
            Button("Intentar de nuevo", action: alReintentar).bold().tint(Color(.texto))
        }
    }
}

/// El retrato, el nombre y el correo. También es el renglón de Ajustes.
struct QuienTieneLaCuenta: View {
    let estado: ConCuenta

    var body: some View {
        HStack(spacing: 14) {
            Image(.retratoCorbata)
                .resizable()
                .scaledToFill()
                .frame(width: 60, height: 68)
                .clipped()
                .padding(5)
                .background(Color(.tinta))
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(estado.nombre).font(.title3.bold())
                if !estado.correo.isEmpty { Text(estado.correo).font(.subheadline) }
            }
        }
        .foregroundStyle(Color(.texto))
        .padding(.vertical, 4)
        .accessibilityElement(children: .combine)
    }
}
