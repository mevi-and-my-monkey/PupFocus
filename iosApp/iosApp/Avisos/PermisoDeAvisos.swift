import Observation
import SwiftUI
import UserNotifications

@MainActor
@Observable
final class PermisoDeAvisos {
    private(set) var concedido = false

    func actualizar() async {
        let estado = await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
        concedido = estado == .authorized || estado == .provisional
    }

    func pedir() async {
        _ = try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound])
        await actualizar()
    }

    func activar() async {
        let estado = await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
        if estado == .denied, let ajustes = URL(string: UIApplication.openNotificationSettingsURLString) {
            await UIApplication.shared.open(ajustes)
        } else {
            await pedir()
        }
    }
}
