import SharedLogic
import UserNotifications

/// Programa los avisos del ciclo con el sistema de Apple. Llegan aunque la app esté cerrada.
final class ProgramadorDeNotificaciones: ProgramadorDeAvisos {
    private let centro = UNUserNotificationCenter.current()

    func programar(avisos: [Aviso]) {
        centro.removeAllPendingNotificationRequests()
        // Los que ya se mostraron hablan del plan anterior.
        centro.removeAllDeliveredNotifications()
        avisos.forEach { centro.add(solicitud(de: $0)) }
    }

    private func solicitud(de aviso: Aviso) -> UNNotificationRequest {
        let contenido = UNMutableNotificationContent()
        contenido.title = aviso.titulo
        contenido.body = aviso.texto
        // Mientras llegan los ladridos, suena el del sistema.
        contenido.sound = aviso.sonido == .ninguno ? nil : .default
        contenido.userInfo = [BotonesDeAviso.cuando: aviso.cuando]
        if !aviso.acciones.isEmpty { contenido.categoryIdentifier = BotonesDeAviso.categoria }

        let falta = Date(timeIntervalSince1970: Double(aviso.cuando) / 1000).timeIntervalSinceNow
        return UNNotificationRequest(
            identifier: String(aviso.cuando),
            content: contenido,
            trigger: UNTimeIntervalNotificationTrigger(timeInterval: max(falta, 0.1), repeats: false)
        )
    }
}
