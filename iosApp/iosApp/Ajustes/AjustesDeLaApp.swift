import SharedLogic
import SwiftUI

typealias ModeloAjustes = Modelo<PresentadorAjustes, EstadoAjustes>

struct AjustesDeLaApp: View {
    let modelo: ModeloAjustes
    let inicio: ModeloInicio
    let permiso: PermisoDeAvisos

    var body: some View {
        NavigationStack {
            PantallaAjustes(
                estado: modelo.estado,
                alRestar: { medida in hacer { p, _ in p.restar(medida: medida) } },
                alSumar: { medida in hacer { p, _ in p.sumar(medida: medida) } },
                alEmpezarSolo: { prendido in hacer { p, _ in p.empezarSolo(prendido: prendido) } },
                alLadrar: { prendido in hacer { p, ahora in p.ladrar(prendido: prendido, ahora: ahora) } },
                alAvisar: avisar,
                alPonerModoNoche: { prendido in
                    hacer { p, _ in p.ponerModoNoche(prendido: prendido, telefonoDeNoche: telefonoDeNoche()) }
                }
            )
        }
    }

    private func avisar(_ prendido: Bool) {
        hacer { p, ahora in p.avisar(prendido: prendido, ahora: ahora) }
        guard prendido, !permiso.concedido else { return }
        Task {
            await permiso.activar()
            // Con el permiso recién dado, los avisos del ciclo se vuelven a programar.
            if permiso.concedido { hacer { p, ahora in p.avisar(prendido: true, ahora: ahora) } }
        }
    }

    /// Inicio también se vuelve a leer: muestra los minutos y las sesiones.
    private func hacer(_ accion: (PresentadorAjustes, Int64) -> Void) {
        modelo.hacer { accion($0, RelojKt.horaDelTelefono()) }
        inicio.hacer { _, _ in }
    }
}
