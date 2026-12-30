import SharedLogic
import SwiftUI

struct Inicio: View {
    let modelo: ModeloInicio

    @Environment(\.scenePhase) private var fase

    var body: some View {
        contenido
            .task(id: Momento(visible: fase != .background, acciones: modelo.acciones)) {
                if fase != .background { await modelo.seguirElReloj() }
            }
    }

    @ViewBuilder
    private var contenido: some View {
        switch modelo.estado {
        case let estado as EstadoAntesDeEmpezar:
            PantallaAntesDeEmpezar(
                estado: estado,
                alElegirActividad: { actividad in modelo.hacer { p, _ in p.elegir(actividad: actividad) } },
                alRestar: { modelo.hacer { p, _ in p.restarMinutos() } },
                alSumar: { modelo.hacer { p, _ in p.sumarMinutos() } },
                alEmpezar: { modelo.hacer { p, ahora in p.empezar(ahora: ahora) } }
            )
        case let estado as EstadoConcentracion:
            PantallaConcentracion(
                estado: estado,
                alReiniciar: { modelo.hacer { p, ahora in p.reiniciar(ahora: ahora) } },
                alPausarOContinuar: { modelo.hacer { p, ahora in p.pausarOContinuar(ahora: ahora) } },
                alSaltar: { modelo.hacer { p, ahora in p.saltar(ahora: ahora) } }
            )
        default:
            EmptyView()
        }
    }

    /// Al volver a la app, o después de una acción, el reloj se vuelve a consultar de inmediato.
    private struct Momento: Equatable {
        let visible: Bool
        let acciones: Int
    }
}
