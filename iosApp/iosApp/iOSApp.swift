import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    @State private var inicio: ModeloInicio
    private let botones: BotonesDeAviso

    init() {
        let dependencias = Dependencias(almacen: AlmacenIos(), programador: ProgramadorDeNotificaciones())
        _inicio = State(initialValue: ModeloInicio(presentador: dependencias.inicio))
        botones = BotonesDeAviso(control: dependencias.control)
        botones.activar()
    }

    var body: some Scene {
        WindowGroup {
            PantallaPrincipal(inicio: inicio) { botones.inicioALaVista = $0 }
        }
    }
}
