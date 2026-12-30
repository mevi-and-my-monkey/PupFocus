import SharedLogic
import SwiftUI

struct PantallaRincon: View {
    let estado: EstadoRincon
    let alTocar: (String) -> Void
    let alIrAlAnterior: () -> Void
    let alIrAlSiguiente: () -> Void
    let alVestir: () -> Void

    var body: some View {
        EscenaYPanel(detalle: estado.detalle, alineado: .leading) {
            EscenaDelLugar(habitacion: estado.habitacion)
        } panel: {
            if let abierto = estado.panel as? LugarAbierto {
                Opciones(
                    titulo: "Toca un objeto para ponerlo o quitarlo",
                    opciones: abierto.objetos, siluetas: false, alTocar: alTocar
                )
            } else if let cerrado = estado.panel as? LugarCerrado {
                Cerrado(panel: cerrado, alIrAlAnterior: alIrAlAnterior)
            }
        }
        .background(estado.habitacion.lugar.pared.ignoresSafeArea())
        .navigationTitle(estado.nombre)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                if estado.seViste {
                    Button("Vestirlo", action: alVestir)
                } else {
                    Button("Lugar anterior", systemImage: "chevron.left", action: alIrAlAnterior)
                }
            }
            if estado.haySiguiente {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Lugar siguiente", systemImage: "chevron.right", action: alIrAlSiguiente)
                }
            }
        }
        // Al cambiar de lugar, VoiceOver dice cuál es.
        .onChange(of: estado.nombre) {
            AccessibilityNotification.Announcement("\(estado.nombre), \(estado.detalle)").post()
        }
    }
}

/// La escena arriba y el panel verde abajo. Con letra muy grande el panel se desliza, para que Ramón siempre se vea.
struct EscenaYPanel<Escena: View, Panel: View>: View {
    let detalle: String
    let alineado: Alignment
    @ViewBuilder let escena: () -> Escena
    @ViewBuilder let panel: () -> Panel

    @Environment(\.dynamicTypeSize) private var letra

    var body: some View {
        GeometryReader { pantalla in
            VStack(spacing: 0) {
                if letra.isAccessibilitySize {
                    textoDelDetalle
                    escena()
                    ScrollView { panel() }
                        .frame(height: pantalla.size.height * 0.52)
                        .panelInferior()
                } else {
                    escena().overlay(alignment: Alignment(horizontal: alineado.horizontal, vertical: .top)) { textoDelDetalle }
                    panel().panelInferior()
                }
            }
        }
    }

    private var textoDelDetalle: some View {
        Text(detalle)
            .font(.subheadline.weight(.medium))
            .foregroundStyle(Color(.texto))
            .padding(.horizontal, 18)
            .frame(maxWidth: .infinity, alignment: alineado)
    }
}

private struct Cerrado: View {
    let panel: LugarCerrado
    let alIrAlAnterior: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Label {
                Text("Todavía está cerrado").font(.title3.bold())
            } icon: {
                Image(systemName: "lock.fill").font(.title).foregroundStyle(Color(.durazno))
            }
            Text(panel.explicacion)
            BotonPrincipal(texto: panel.boton, accion: alIrAlAnterior)
        }
        .fixedSize(horizontal: false, vertical: true)
        .foregroundStyle(Color(.crema))
        .padding(.horizontal, 24)
        .padding(.top, 22)
        .padding(.bottom, 16)
    }
}

#Preview("Cerrada") {
    NavigationStack {
        PantallaRincon(
            estado: EstadoRincon(
                habitacion: Habitacion(
                    lugar: .recamara, detras: ["luna", "canasta", "camagris", "pato", "gato"], delante: [], cerrada: true
                ),
                nombre: "Recámara", detalle: "Cerrada", hayAnterior: true, haySiguiente: true,
                panel: LugarCerrado(
                    explicacion: "Completa la sala para abrirla. Te falta 1 objeto: el librero, en 2 sesiones.",
                    boton: "Ver la sala"
                )
            ),
            alTocar: { _ in }, alIrAlAnterior: {}, alIrAlSiguiente: {}, alVestir: {}
        )
    }
}
