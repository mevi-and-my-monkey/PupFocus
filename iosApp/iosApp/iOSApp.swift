import AppIntents
import FirebaseCore
import GoogleSignIn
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
        // Lee GoogleService-Info.plist, que se descarga de Firebase y no se sube a GitHub.
        FirebaseApp.configure()
        let dependencias = Dependencias(
            almacen: AlmacenIos(), programador: ProgramadorDeNotificaciones(), bloqueo: bloqueo,
            cuentas: CuentasDeFirebase(), nube: NubeDeFirestore()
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
                // Google regresa a la app con un enlace.
                .onOpenURL { GIDSignIn.sharedInstance.handle($0) }
        }
    }
}
