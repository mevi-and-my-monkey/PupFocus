import SharedLogic
import UserNotifications

/// Recibe los botones de los avisos, también con la app cerrada, y se los pasa al ciclo.
final class BotonesDeAviso: NSObject, UNUserNotificationCenterDelegate {
    static let categoria = "sesion"
    static let cuando = "cuando"

    /// Con Inicio a la vista, el aviso solo suena: la pantalla ya cuenta lo mismo.
    @MainActor var inicioALaVista = false
    private let control: ControlDelCiclo
    private let bloqueo: ActividadDelTiempo

    init(control: ControlDelCiclo, bloqueo: ActividadDelTiempo) {
        self.control = control
        self.bloqueo = bloqueo
    }

    /// Hay que llamarlo antes de que la app termine de abrir, para no perder el botón que la despertó.
    func activar() {
        let centro = UNUserNotificationCenter.current()
        centro.delegate = self
        let botones = AccionDeAviso.entries.map {
            UNNotificationAction(identifier: $0.name, title: $0.texto)
        }
        centro.setNotificationCategories([
            UNNotificationCategory(identifier: Self.categoria, actions: botones, intentIdentifiers: []),
        ])
    }

    @MainActor
    func userNotificationCenter(
        _ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse
    ) async {
        let accion = AccionDeAviso.entries.first { $0.name == response.actionIdentifier }
        let cuando = response.notification.request.content.userInfo[Self.cuando] as? Int64
        guard let accion, let cuando else { return }
        control.responder(accion: accion, avisoDe: cuando, ahora: RelojKt.horaDelTelefono())
        await bloqueo.terminarCambios()
    }

    /// Con la app abierta, el aviso aparece arriba y la pantalla no cambia sola.
    @MainActor
    func userNotificationCenter(
        _ center: UNUserNotificationCenter, willPresent notification: UNNotification
    ) async -> UNNotificationPresentationOptions {
        inicioALaVista ? [.sound] : [.banner, .list, .sound]
    }
}
