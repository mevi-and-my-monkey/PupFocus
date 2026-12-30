import SharedLogic
import SwiftUI

struct PantallaPrincipal: View {
    let inicio: ModeloInicio
    /// Dice si Inicio está a la vista: ahí el aviso no hace falta, porque la pantalla ya lo cuenta.
    let alVerInicio: (Bool) -> Void

    @Environment(\.scenePhase) private var fase
    @State private var lugar = Lugar.inicio
    @State private var rincon: Modelo<PresentadorRincon, EstadoRincon>
    @State private var ropa: Modelo<PresentadorRopa, EstadoRopa>
    @State private var progreso: Modelo<PresentadorProgreso, any EstadoProgreso>
    @State private var historial: Modelo<PresentadorHistorial, EstadoHistorial>

    init(dependencias: Dependencias, inicio: ModeloInicio, alVerInicio: @escaping (Bool) -> Void) {
        self.inicio = inicio
        self.alVerInicio = alVerInicio
        _rincon = State(initialValue: Modelo(dependencias.rincon) { p, _ in p.estado() })
        _ropa = State(initialValue: Modelo(dependencias.ropa) { p, _ in p.estado() })
        _progreso = State(initialValue: Modelo(dependencias.progreso) { p, ahora in p.estado(ahora: ahora) })
        _historial = State(initialValue: Modelo(dependencias.historial) { p, ahora in p.estado(ahora: ahora) })
    }

    private enum Lugar { case inicio, rincon, progreso, ajustes }

    var body: some View {
        TabView(selection: $lugar) {
            Tab("Inicio", systemImage: "house.fill", value: .inicio) { Inicio(modelo: inicio) }
            Tab("Rincón", systemImage: "lamp.table.fill", value: .rincon) {
                Rincon(rincon: rincon, ropa: ropa).alDia(rincon, novedades: inicio.novedades)
            }
            Tab("Progreso", systemImage: "chart.bar.fill", value: .progreso) {
                Progreso(progreso: progreso, historial: historial) { lugar = .inicio }
                    .alDia(progreso, novedades: inicio.novedades)
                    .alDia(historial, novedades: inicio.novedades)
            }
            Tab("Ajustes", systemImage: "gearshape.fill", value: .ajustes) { PantallaPendiente(titulo: "Ajustes") }
        }
        .tint(Color(.accion))
        .environment(\.atuendo, ropa.estado.atuendo)
        .environment(\.inicioALaVista, lugar == .inicio)
        .alDia(ropa, novedades: inicio.novedades)
        // Sigue el reloj en cualquier pestaña, para anotar cada sesión aunque Inicio no esté a la vista.
        .task(id: Momento(visible: fase != .background, acciones: inicio.acciones)) {
            if fase != .background { await inicio.seguirElReloj() }
        }
        .onChange(of: fase, initial: true) {
            if fase == .active { inicio.hacer { p, ahora in p.alAbrirLaApp(ahora: ahora) } }
        }
        .onChange(of: lugar, initial: true) { alVerInicio(lugar == .inicio) }
    }

    /// Al volver a la app, o después de una acción, el reloj se vuelve a consultar de inmediato.
    private struct Momento: Equatable {
        let visible: Bool
        let acciones: Int
    }
}

/// Solo el título, mientras llega la fase de cada lugar.
private struct PantallaPendiente: View {
    let titulo: String

    var body: some View {
        NavigationStack {
            Color(.pared)
                .ignoresSafeArea()
                .navigationTitle(titulo)
        }
    }
}
