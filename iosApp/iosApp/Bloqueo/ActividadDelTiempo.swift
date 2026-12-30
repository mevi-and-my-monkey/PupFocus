import ActivityKit
import Foundation
import SharedLogic

/// El tiempo en la pantalla de bloqueo y en la Dynamic Island. iOS lo cuenta solo hasta la hora de fin.
final class ActividadDelTiempo: PantallaDeBloqueo {
    private typealias Actividad = Activity<AtributosDelTiempo>
    private var pendiente: Task<Void, Never>?

    func mostrar(ciclo: Ciclo?, ahora: Int64) {
        let contenido = ciclo.flatMap { TarjetasDeBloqueoKt.tarjetasDe(ciclo: $0, ahora: ahora) }.map(contenido)
        let anterior = pendiente
        // Uno tras otro, para que el último cambio sea el que se queda.
        pendiente = Task { @MainActor in
            await anterior?.value
            await poner(contenido)
        }
    }

    /// Con la app cerrada, iOS la vuelve a dormir en cuanto acaba el botón: hay que esperar el cambio.
    func terminarCambios() async { await pendiente?.value }

    @MainActor
    private func poner(_ contenido: ActivityContent<AtributosDelTiempo.ContentState>?) async {
        let vivas = Actividad.activities.filter { $0.activityState == .active || $0.activityState == .stale }
        guard let contenido else {
            for actividad in vivas { await actividad.end(nil, dismissalPolicy: .immediate) }
            return
        }
        if let actividad = vivas.first {
            await actividad.update(contenido)
        } else {
            // Falla si la persona apagó las actividades en vivo o la app no está abierta: la sesión sigue igual.
            _ = try? Actividad.request(attributes: AtributosDelTiempo(), content: contenido)
        }
    }

    private func contenido(_ tarjetas: TarjetasDeBloqueo) -> ActivityContent<AtributosDelTiempo.ContentState> {
        ActivityContent(
            state: .init(actual: tarjeta(tarjetas.actual), siguiente: tarjetas.siguiente.map(tarjeta)),
            staleDate: tarjetas.cambiaEn.map { fecha($0.int64Value) }
        )
    }

    private func tarjeta(_ de: TarjetaDeBloqueo) -> AtributosDelTiempo.Tarjeta {
        .init(
            titulo: de.titulo, detalle: de.detalle, ramonDuerme: de.ramonDuerme, reloj: de.reloj.map(reloj),
            botones: de.botones.map { .init(accion: $0.accion.name, texto: $0.texto) }
        )
    }

    private func reloj(_ de: RelojDeBloqueo) -> AtributosDelTiempo.Reloj {
        if let detenido = de.detenido {
            return .detenido(texto: detenido.texto, hablado: detenido.hablado, avance: Double(de.avance))
        }
        let hasta = TarjetasDeBloqueoKt.hastaLas(hora: horaLocal(de.fin))
        return .corriendo(fecha(de.inicio)...fecha(de.fin), hasta: hasta)
    }

    private func fecha(_ milisegundos: Int64) -> Date { Date(timeIntervalSince1970: Double(milisegundos) / 1000) }
}
