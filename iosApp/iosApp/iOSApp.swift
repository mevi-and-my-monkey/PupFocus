import AppIntents
import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    @State private var inicio: ModeloInicio
    private let dependencias: Dependencias
    private let botones: BotonesDeAviso
    private let permiso = PermisoDeAvisos()

    init() {
        let bloqueo = ActividadDelTiempo()
        // Se cambia por Firebase al conectarlo.
        let nube = NubeDeMuestra()
        let dependencias = Dependencias(
            almacen: AlmacenIos(), programador: ProgramadorDeNotificaciones(), bloqueo: bloqueo,
            cuentas: nube, nube: nube
        )
        self.dependencias = dependencias
        _inicio = State(initialValue: ModeloInicio(presentador: dependencias.inicio, permiso: permiso))
        botones = BotonesDeAviso(control: dependencias.control, bloqueo: bloqueo)
        botones.activar()
        AppDependencyManager.shared.add(dependency: BotonesDelTiempo { [control = dependencias.control] nombre in
            guard let accion = AccionDeBloqueo.entries.first(where: { $0.name == nombre }) else { return }
            control.responder(accion: accion, ahora: RelojKt.horaDelTelefono())
            await bloqueo.terminarCambios()
        })
    }

    var body: some Scene {
        WindowGroup {
            Raiz(dependencias: dependencias, inicio: inicio, permiso: permiso) { botones.inicioALaVista = $0 }
        }
    }
}
