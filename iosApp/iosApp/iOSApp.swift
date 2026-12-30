import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    @State private var inicio: ModeloInicio
    private let dependencias: Dependencias
    private let botones: BotonesDeAviso

    init() {
        let dependencias = Dependencias(almacen: AlmacenIos(), programador: ProgramadorDeNotificaciones())
        self.dependencias = dependencias
        _inicio = State(initialValue: ModeloInicio(presentador: dependencias.inicio))
        botones = BotonesDeAviso(control: dependencias.control)
        botones.activar()
    }

    var body: some Scene {
        WindowGroup {
            PantallaPrincipal(dependencias: dependencias, inicio: inicio) { botones.inicioALaVista = $0 }
        }
    }
}
