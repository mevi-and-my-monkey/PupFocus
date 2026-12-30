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
    @State private var barraClara = false
    @State private var pasos: Modelo<PresentadorPasos, EstadoPasos>
    @State private var ajustes: ModeloAjustes
    @State private var cuenta: ModeloCuenta
    @State private var acceso: Modelo<PresentadorAcceso, EstadoAcceso>

    init(
        dependencias: Dependencias, inicio: ModeloInicio, permiso: PermisoDeAvisos, alVerInicio: @escaping (Bool) -> Void
    ) {
        self.dependencias = dependencias
        self.inicio = inicio
        self.permiso = permiso
        self.alVerInicio = alVerInicio
        _pasos = State(initialValue: Modelo(dependencias.pasos) { p, _ in p.estado() })
        _cuenta = State(initialValue: Modelo(dependencias.cuenta) { p, ahora in p.estado(ahora: ahora) })
        _acceso = State(initialValue: Modelo(dependencias.acceso) { p, _ in p.estado() })
        _ajustes = State(initialValue: Modelo(dependencias.ajustes) { p, _ in
            p.estado(avisosPermitidos: permiso.concedido, telefonoDeNoche: telefonoDeNoche())
        })
    }

    var body: some View {
        Group {
            if pasos.estado.terminados {
                PantallaPrincipal(dependencias: dependencias, inicio: inicio, alVerInicio: alVerInicio) {
                    AjustesDeLaApp(
                        modelo: ajustes, inicio: inicio, permiso: permiso, cuenta: cuenta, acceso: acceso
                    ) {
                        pasos.hacer { $0.volverAEmpezar() }
                        inicio.volverALeer()
                    }
                }
            } else {
                PrimerosPasos(modelo: pasos, acceso: acceso, alEntrar: inicio.volverALeer)
            }
        }
        .conBarraClara($barraClara, modo: modoDeLaApp, elegido: ajustes.estado.sigueAlTelefono ? nil : modoDeLaApp)
        .alDia(ajustes, novedades: inicio.acciones)
        .alDia(pasos, novedades: inicio.novedades)
        .alDia(cuenta, novedades: inicio.novedades)
        // La copia se hace al abrir la app y con cada sesión que se anota.
        .task(id: MomentoDeCopiar(abierta: fase == .active, anotadas: inicio.anotadas)) {
            guard fase == .active else { return }
            cuenta.hacer { $0.guardarCopia(ahora: RelojKt.horaDelTelefono(), alTerminar: inicio.volverALeer) }
        }
        .onChange(of: modo) { ajustes.refrescar() }
        // Con la barra clara no se nota si el teléfono cambió de modo.
        .onChange(of: barraClara) { ajustes.refrescar() }
        .onChange(of: permiso.concedido) { ajustes.refrescar() }
        // El permiso se puede cambiar en los ajustes del teléfono.
        .task(id: fase) { if fase == .active { await permiso.actualizar() } }
    }

    private var modoDeLaApp: ColorScheme { ajustes.estado.modoNoche ? .dark : .light }
}

private struct MomentoDeCopiar: Equatable {
    let abierta: Bool
    let anotadas: Int
}

/// El modo del teléfono, aunque la app se vea en el otro.
@MainActor
func telefonoDeNoche() -> Bool { UIScreen.main.traitCollection.userInterfaceStyle == .dark }
