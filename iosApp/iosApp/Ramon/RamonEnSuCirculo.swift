import SwiftUI

/// Ramón delante de su círculo claro. Todo se apoya abajo; con menos espacio, se encoge.
struct RamonEnSuCirculo<Ramon: View>: View {
    /// Medidas del diseño desde el centro de abajo; hacia abajo es positivo.
    struct Encuadre {
        let alto: CGFloat
        let circulo: CGFloat
        let circuloAbajo: CGFloat
        let anchoDeRamon: CGFloat
        let derecha: CGFloat
        let abajo: CGFloat
    }

    let encuadre: Encuadre
    @ViewBuilder let ramon: () -> Ramon

    var body: some View {
        GeometryReader { espacio in
            let escala = min(1, espacio.size.height / encuadre.alto)
            ZStack(alignment: .bottom) {
                Circle()
                    .fill(Color(.halo))
                    .frame(width: encuadre.circulo * escala, height: encuadre.circulo * escala)
                    .offset(y: encuadre.circuloAbajo * escala)
                ramon()
                    .frame(
                        width: encuadre.anchoDeRamon * escala,
                        height: encuadre.anchoDeRamon * escala / RamonSentado.proporcion
                    )
                    .offset(x: encuadre.derecha * escala, y: encuadre.abajo * escala)
            }
            .frame(width: espacio.size.width, height: espacio.size.height, alignment: .bottom)
        }
    }
}

extension RamonEnSuCirculo where Ramon == RamonSaluda {
    static var saluda: Self {
        Self(encuadre: Encuadre(
            alto: 246, circulo: 242, circuloAbajo: 23, anchoDeRamon: 202, derecha: 13, abajo: 57
        )) { RamonSaluda() }
    }
}

extension RamonEnSuCirculo where Ramon == RamonCelebra {
    static var celebra: Self {
        Self(encuadre: Encuadre(
            alto: 323, circulo: 260, circuloAbajo: -63, anchoDeRamon: 240, derecha: -1, abajo: 10
        )) { RamonCelebra() }
    }
}

extension RamonEnSuCirculo where Ramon == RamonSentado {
    static var alVolver: Self {
        Self(encuadre: Encuadre(
            alto: 209, circulo: 196, circuloAbajo: -13, anchoDeRamon: 197, derecha: 3, abajo: 51
        )) { RamonSentado() }
    }
}
