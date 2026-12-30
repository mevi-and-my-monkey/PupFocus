import SharedLogic
import SwiftUI

struct PantallaConcentracion: View {
    let estado: EstadoConcentracion
    let alReiniciar: () -> Void
    let alPausar: () -> Void
    let alSaltar: () -> Void

    @Environment(\.colorScheme) private var modo

    var body: some View {
        VStack(spacing: 0) {
            encabezado
            temporizador
            EscenaDeRamon()
            controles
        }
        .background {
            ZStack {
                Color(.pared)
                if modo == .dark { Estrellas() }
            }
            .ignoresSafeArea()
        }
    }

    private var encabezado: some View {
        ViewThatFits(in: .horizontal) {
            HStack(alignment: .firstTextBaseline) {
                Text(estado.saludo)
                Spacer()
                Text(estado.racha)
            }
            .lineLimit(1)
            // Con letra muy grande no caben juntos: uno debajo del otro.
            VStack(alignment: .leading) {
                Text(estado.saludo)
                Text(estado.racha)
            }
            .fixedSize(horizontal: false, vertical: true)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .font(.body.weight(.medium))
        .foregroundStyle(Color(.texto))
        .padding(.horizontal, 24)
        .padding(.top, 8)
    }

    private var temporizador: some View {
        Text(estado.tiempo)
            .font(.custom("YoungSerif-Regular", size: 88, relativeTo: .largeTitle))
            .lineLimit(1)
            .minimumScaleFactor(0.4)
            .foregroundStyle(Color(.texto))
            .padding(.horizontal, 24)
            .accessibilityLabel(estado.tiempoHablado)
    }

    private var controles: some View {
        HStack(spacing: 20) {
            BotonRedondo(nombre: "Reiniciar", icono: "arrow.counterclockwise", color: Color(.crema), accion: alReiniciar)
            BotonRedondo(nombre: "Pausar", icono: "pause.fill", color: Color(.durazno), grande: true, accion: alPausar)
            BotonRedondo(nombre: "Saltar", icono: "forward.end.fill", color: Color(.crema), accion: alSaltar)
        }
        .padding(.vertical, 18)
        .frame(maxWidth: .infinity)
        .background {
            ZStack {
                Color(.verde)
                TelaDePuntos()
            }
            .clipShape(.rect(topLeadingRadius: 26, topTrailingRadius: 26))
            .ignoresSafeArea()
        }
    }
}

private struct BotonRedondo: View {
    let nombre: String
    let icono: String
    let color: Color
    var grande = false
    let accion: () -> Void

    var body: some View {
        Button(action: accion) {
            Label(nombre, systemImage: icono)
                .labelStyle(.iconOnly)
                .font(.system(size: grande ? 30 : 20, weight: .bold))
                .frame(width: grande ? 44 : 26, height: grande ? 44 : 26)
        }
        .buttonStyle(.borderedProminent)
        .buttonBorderShape(.circle)
        .controlSize(.large)
        .tint(color)
        .foregroundStyle(Color(.tinta))
    }
}

#Preview("Día") {
    PantallaConcentracion(
        estado: EstadoConcentracionKt.ejemploConcentracion(), alReiniciar: {}, alPausar: {}, alSaltar: {}
    )
}

#Preview("Noche") {
    PantallaConcentracion(
        estado: EstadoConcentracionKt.ejemploConcentracion(), alReiniciar: {}, alPausar: {}, alSaltar: {}
    )
    .preferredColorScheme(.dark)
}
