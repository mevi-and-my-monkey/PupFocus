import SharedLogic
import SwiftUI

/// Los primeros pasos la primera vez, y después la app. Aquí se pone también el modo noche, para todo.
struct Raiz: View {
    let dependencias: Dependencias
    let inicio: ModeloInicio
    let permiso: PermisoDeAvisos
    let alVerInicio: (Bool) -> Void

    @Environment(\.scenePhase) private var fase
    @Environment(\.colorScheme) private var modo
    @State private var pasos: Modelo<PresentadorPasos, EstadoPasos>
    @State private var ajustes: ModeloAjustes

    init(
        dependencias: Dependencias, inicio: ModeloInicio, permiso: PermisoDeAvisos, alVerInicio: @escaping (Bool) -> Void
    ) {
        self.dependencias = dependencias
        self.inicio = inicio
        self.permiso = permiso
        self.alVerInicio = alVerInicio
        _pasos = State(initialValue: Modelo(dependencias.pasos) { p, _ in p.estado() })
        _ajustes = State(initialValue: Modelo(dependencias.ajustes) { p, _ in
            p.estado(avisosPermitidos: permiso.concedido, telefonoDeNoche: telefonoDeNoche())
        })
    }

    var body: some View {
        Group {
            if pasos.estado.terminados {
                PantallaPrincipal(dependencias: dependencias, inicio: inicio, alVerInicio: alVerInicio) {
                    AjustesDeLaApp(modelo: ajustes, inicio: inicio, permiso: permiso)
                }
            } else {
                PrimerosPasos(modelo: pasos)
            }
        }
        .preferredColorScheme(ajustes.estado.sigueAlTelefono ? nil : ajustes.estado.modoNoche ? .dark : .light)
        .alDia(ajustes, novedades: inicio.acciones)
        .onChange(of: modo) { ajustes.refrescar() }
        .onChange(of: permiso.concedido) { ajustes.refrescar() }
        // El permiso se puede cambiar en los ajustes del teléfono.
        .task(id: fase) { if fase == .active { await permiso.actualizar() } }
    }
}

/// El modo del teléfono, aunque la app se vea en el otro.
@MainActor
func telefonoDeNoche() -> Bool { UIScreen.main.traitCollection.userInterfaceStyle == .dark }
