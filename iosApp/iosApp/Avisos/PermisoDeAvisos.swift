import Observation
import SwiftUI
import UserNotifications

/// El permiso del teléfono para mandar avisos.
@MainActor
@Observable
final class PermisoDeAvisos {
    private(set) var concedido = false

    func actualizar() async {
        let estado = await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
        concedido = estado == .authorized || estado == .provisional
    }

    /// Abre la pregunta de Apple. Si ya se contestó, no aparece otra vez.
    func pedir() async {
        _ = try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound])
        await actualizar()
    }

    /// Igual, pero si ya se había dicho que no, abre los ajustes del teléfono.
    func activar() async {
        let estado = await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
        if estado == .denied, let ajustes = URL(string: UIApplication.openNotificationSettingsURLString) {
            await UIApplication.shared.open(ajustes)
        } else {
            await pedir()
        }
    }
}
