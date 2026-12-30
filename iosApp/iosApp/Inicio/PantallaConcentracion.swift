import SharedLogic
import SwiftUI

struct PantallaConcentracion: View {
    let estado: EstadoConcentracion
    let alReiniciar: () -> Void
    let alPausarOContinuar: () -> Void
    let alPausarUnRato: () -> Void
    let alTerminar: () -> Void

    @Environment(\.colorScheme) private var modo
    @State private var terminando = false

    var body: some View {
        VStack(spacing: 0) {
            encabezado
            Temporizador(tiempo: estado.tiempo)
                .foregroundStyle(Color(.texto))
                .padding(.horizontal, 24)
            EscenaDeRamon(encuadre: .concentracion)
            controles
        }
        .background {
            ZStack {
                Color(.pared)
                if modo == .dark { Estrellas() }
            }
            .ignoresSafeArea()
        }
        .sheet(isPresented: $terminando) {
            HojaTerminarAntes(explicacion: estado.alTerminarAntes, alPausar: alPausarUnRato, alTerminar: alTerminar)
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

    private var controles: some View {
        HStack(spacing: 20) {
            BotonRedondo(nombre: "Reiniciar", icono: "arrow.counterclockwise", color: Color(.crema), accion: alReiniciar)
            BotonRedondo(
                nombre: estado.enPausa ? "Continuar" : "Pausar",
                icono: estado.enPausa ? "play.fill" : "pause.fill",
                color: Color(.durazno), grande: true, accion: alPausarOContinuar
            )
            BotonRedondo(nombre: "Saltar", icono: "forward.end.fill", color: Color(.crema)) { terminando = true }
        }
        .padding(.vertical, 18)
        .frame(maxWidth: .infinity)
        .panelInferior { TelaDePuntos() }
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
    PantallaConcentracion(estado: .muestra, alReiniciar: {}, alPausarOContinuar: {}, alPausarUnRato: {}, alTerminar: {})
}

#Preview("Noche") {
    PantallaConcentracion(estado: .muestra, alReiniciar: {}, alPausarOContinuar: {}, alPausarUnRato: {}, alTerminar: {})
        .preferredColorScheme(.dark)
}

private extension EstadoConcentracion {
    static let muestra = EstadoConcentracionKt.estadoConcentracion(
        nombre: "Sam", diasDeRacha: 5, faltanMs: 1_067_000, enPausa: false
    )
}
