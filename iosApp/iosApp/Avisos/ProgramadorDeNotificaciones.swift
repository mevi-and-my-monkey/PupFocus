import SharedLogic
import UserNotifications

final class ProgramadorDeNotificaciones: ProgramadorDeAvisos {
    private let centro = UNUserNotificationCenter.current()

    func programar(avisos: [Aviso]) {
        centro.removeAllPendingNotificationRequests()
        centro.removeAllDeliveredNotifications()
        avisos.forEach { centro.add(solicitud(de: $0)) }
    }

    private func solicitud(de aviso: Aviso) -> UNNotificationRequest {
        let contenido = UNMutableNotificationContent()
        contenido.title = aviso.titulo
        contenido.body = aviso.texto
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
