import SharedLogic
import SwiftUI

/// Dibuja el momento actual.
struct Inicio: View {
    let modelo: ModeloInicio

    var body: some View {
        switch modelo.estado {
        case let estado as EstadoAntesDeEmpezar:
            PantallaAntesDeEmpezar(
                estado: estado,
                alElegirActividad: { actividad in modelo.hacer { p, _ in p.elegir(actividad: actividad) } },
                alRestar: { modelo.hacer { p, _ in p.restarMinutos() } },
                alSumar: { modelo.hacer { p, _ in p.sumarMinutos() } },
                alEmpezar: { modelo.hacer { p, ahora in p.empezar(ahora: ahora) } }
            )
        case is EstadoPermisoDeAvisos:
            PantallaPermisoDeAvisos(
                alAceptar: { Task { await modelo.aceptarAvisos() } },
                alRechazar: { modelo.hacer { p, ahora in p.responderPermiso(quiereAvisos: false, ahora: ahora) } }
            )
        case let estado as EstadoConcentracion:
            PantallaConcentracion(
                estado: estado,
                alReiniciar: { modelo.hacer { p, ahora in p.reiniciar(ahora: ahora) } },
                alPausarOContinuar: { modelo.hacer { p, ahora in p.pausarOContinuar(ahora: ahora) } },
                alPausarUnRato: { modelo.hacer { p, ahora in p.pausarUnRato(ahora: ahora) } },
                alTerminar: terminar
            )
        case let estado as EstadoSesionCompleta:
            PantallaSesionCompleta(
                estado: estado, alSeguir: saltarDescanso, alDescansar: { modelo.hacer { p, _ in p.tomarDescanso() } }
            )
        case let estado as EstadoDescansoCorto:
            PantallaDescansoCorto(estado: estado, alSaltar: saltarDescanso)
        case let estado as EstadoDescansoLargo:
            PantallaDescansoLargo(estado: estado, alEmpezarOtro: saltarDescanso, alTerminar: terminar)
        case let estado as EstadoAlVolver:
            PantallaAlVolver(
                estado: estado,
                alMarcar: { sesion in modelo.hacer { p, _ in p.marcarODesmarcar(sesion: sesion) } },
                alContar: { modelo.hacer { p, _ in p.contarMarcadas() } }
            )
        default:
            EmptyView()
        }
    }

    private func saltarDescanso() { modelo.hacer { p, ahora in p.saltarDescanso(ahora: ahora) } }
    private func terminar() { modelo.hacer { p, ahora in p.terminar(ahora: ahora) } }
}
