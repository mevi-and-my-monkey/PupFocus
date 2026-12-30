import Observation
import SharedLogic

/// Une el presentador compartido con SwiftUI. Aquí no hay reglas: solo pide el estado y manda acciones.
@MainActor
@Observable
final class ModeloInicio {
    private(set) var estado: any EstadoInicio
    /// Cambia con cada acción, para volver a calcular cuánto falta para el siguiente cambio.
    private(set) var acciones = 0
    /// Cambia cuando se anota una sesión: es momento de copiarla a la cuenta.
    private(set) var anotadas = 0
    /// Cambia con cada sesión y con lo que llega de la cuenta, porque también cambian el rincón y el progreso.
    private(set) var novedades = 0
    private let presentador: PresentadorInicio
    private let permiso: PermisoDeAvisos

    init(presentador: PresentadorInicio, permiso: PermisoDeAvisos) {
        self.presentador = presentador
        self.permiso = permiso
        estado = presentador.estado(ahora: RelojKt.horaDelTelefono())
    }

    func hacer(_ accion: (PresentadorInicio, Int64) -> Void) {
        let ahora = RelojKt.horaDelTelefono()
        accion(presentador, ahora)
        estado = presentador.estado(ahora: ahora)
        acciones += 1
    }

    /// Cambió lo guardado en el teléfono: todo se vuelve a leer.
    func volverALeer() {
        novedades += 1
        hacer { _, _ in }
    }

    /// Sin permiso del teléfono la sesión empieza igual.
    func aceptarAvisos() async {
        await permiso.pedir()
        hacer { p, ahora in p.responderPermiso(quiereAvisos: true, ahora: ahora) }
    }

    /// Solo avisa cuándo volver a dibujar: el tiempo siempre sale del reloj.
    func seguirElReloj() async {
        while !Task.isCancelled {
            let ahora = RelojKt.horaDelTelefono()
            if presentador.alPasarElTiempo(ahora: ahora) {
                anotadas += 1
                novedades += 1
            }
            estado = presentador.estado(ahora: ahora)
            try? await Task.sleep(for: .milliseconds(presentador.esperaHastaElCambio(ahora: ahora)))
        }
    }
}
