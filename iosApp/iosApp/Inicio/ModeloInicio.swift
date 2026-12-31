import Observation
import SharedLogic

@MainActor
@Observable
final class ModeloInicio {
    private(set) var estado: any EstadoInicio
    private(set) var acciones = 0
    private(set) var anotadas = 0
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

    func volverALeer() {
        novedades += 1
        hacer { _, _ in }
    }

    func aceptarAvisos() async {
        await permiso.pedir()
        hacer { p, ahora in p.responderPermiso(quiereAvisos: true, ahora: ahora) }
    }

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
