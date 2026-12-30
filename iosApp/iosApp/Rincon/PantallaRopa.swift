import SharedLogic
import SwiftUI

struct PantallaRopa: View {
    let estado: EstadoRopa
    let alTocar: (String) -> Void

    var body: some View {
        EscenaYPanel(detalle: estado.detalle, alineado: .center) {
            Probador()
        } panel: {
            Opciones(
                titulo: "La ropa se gana con días de racha",
                opciones: estado.prendas, siluetas: true, alTocar: alTocar
            )
        }
        .background(Color(dia: 0xF7DEA0, noche: 0x33304E).ignoresSafeArea())
        .navigationTitle("Su ropa")
        .navigationBarTitleDisplayMode(.inline)
    }
}

/// Ramón de cuerpo entero sobre su tapete. Medidas del diseño; crece con la pantalla.
private struct Probador: View {
    var body: some View {
        GeometryReader { espacio in
            // 345 es lo que mide con gorro.
            let escala = max(0, min(espacio.size.width / 320, espacio.size.height / 345))
            ZStack(alignment: .bottom) {
                Ellipse()
                    .fill(Color(.guinda))
                    .frame(width: 252 * escala, height: 43 * escala)
                    .offset(y: 21 * escala)
                RamonSentado()
                    .frame(width: 216 * escala, height: 216 * escala / RamonSentado.proporcion)
                    .offset(x: 10 * escala)
            }
            .frame(width: espacio.size.width, height: espacio.size.height, alignment: .bottom)
        }
    }
}
