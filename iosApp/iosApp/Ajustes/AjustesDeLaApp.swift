import SharedLogic
import SwiftUI

typealias ModeloAjustes = Modelo<PresentadorAjustes, EstadoAjustes>

struct AjustesDeLaApp: View {
    let modelo: ModeloAjustes
    let inicio: ModeloInicio
    let permiso: PermisoDeAvisos
    let cuenta: ModeloCuenta
    let acceso: Modelo<PresentadorAcceso, EstadoAcceso>
    /// La persona pudo borrar todo: la app vuelve a la bienvenida.
    let alBorrar: () -> Void

    @State private var entrando = false

    var body: some View {
        NavigationStack {
            PantallaAjustes(
                estado: modelo.estado,
                cuenta: cuenta.estado,
                alEntrar: {
                    acceso.hacer { $0.abrir(modo: .crear) }
                    entrando = true
                },
                tuCuenta: TuCuenta(modelo: cuenta, alCambiar: inicio.volverALeer, alBorrar: alBorrar),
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
        .sheet(isPresented: $entrando) { Acceso(modelo: acceso, alEntrar: inicio.volverALeer) }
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
