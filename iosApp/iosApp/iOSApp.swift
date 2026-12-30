import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    @State private var inicio: ModeloInicio
    private let dependencias: Dependencias
    private let botones: BotonesDeAviso
    private let permiso = PermisoDeAvisos()

    init() {
        let dependencias = Dependencias(almacen: AlmacenIos(), programador: ProgramadorDeNotificaciones())
        self.dependencias = dependencias
        _inicio = State(initialValue: ModeloInicio(presentador: dependencias.inicio, permiso: permiso))
        botones = BotonesDeAviso(control: dependencias.control)
        botones.activar()
    }

    var body: some Scene {
        WindowGroup {
            Raiz(dependencias: dependencias, inicio: inicio, permiso: permiso) { botones.inicioALaVista = $0 }
        }
    }
}
