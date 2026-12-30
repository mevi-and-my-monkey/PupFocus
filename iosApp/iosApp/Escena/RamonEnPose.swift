import SharedLogic
import SwiftUI

/// Ramón y sus cosas, con su ropa. Mide lo mismo que el diseño, por la escala.
struct RamonEnPose: View {
    let pose: Pose
    let segundos: Double
    /// En pausa no se queda con los ojos cerrados.
    let enPausa: Bool
    let escala: CGFloat

    @Environment(\.atuendo) private var atuendo
    @Environment(\.colorScheme) private var modo

    var body: some View {
        let capas = Poses(atuendo: atuendo, conParpados: !enPausa).capas(pose)
        ZStack(alignment: .topLeading) {
            ForEach(capas.indices, id: \.self) { i in
                dibujo(capas[i])
                    .frame(width: ancho, height: alto, alignment: .topLeading)
                    .seMueve(capas[i].grupo?.movimiento, desde: capas[i].grupo?.eje ?? .center, segundos, escala)
            }
        }
        .frame(width: ancho, height: alto)
    }

    private var ancho: CGFloat { Diseno.tamano.width * escala }
    private var alto: CGFloat { Diseno.tamano.height * escala }

    private func dibujo(_ capa: CapaDeEscena) -> some View {
        let marco = capa.marco
        return Image(capa.nombre).resizable()
            .renderingMode(capa.delColorDelTexto ? .template : .original)
            .foregroundStyle(Color(.texto))
            .colorMultiply(modo == .dark && !capa.delColorDelTexto ? Color(white: 0.9) : .white)
            .frame(width: marco.ancho * escala, height: marco.alto * escala)
            .seMueve(capa.movimiento, desde: marco.eje, segundos, escala)
            .scaleEffect(x: marco.volteado ? -marco.escala : marco.escala, y: marco.escala, anchor: marco.eje)
            .rotationEffect(.degrees(marco.giro), anchor: marco.eje)
            .offset(x: marco.x * escala, y: marco.y * escala)
    }
}

private extension View {
    func seMueve(_ movimiento: Movimiento?, desde eje: UnitPoint, _ t: Double, _ escala: CGFloat) -> some View {
        self
            .scaleEffect(x: movimiento?.ancho?.en(t) ?? 1, y: movimiento?.alto?.en(t) ?? 1, anchor: eje)
            .rotationEffect(.degrees(movimiento?.giro?.en(t) ?? 0), anchor: eje)
            .offset(x: (movimiento?.x?.en(t) ?? 0) * escala, y: (movimiento?.y?.en(t) ?? 0) * escala)
            .opacity(movimiento?.opacidad?.en(t) ?? 1)
    }
}
