import SharedLogic
import SwiftUI

/// Un libro por cada día de la semana; el más alto es el día con más tiempo.
struct RepisaDeLaSemana: View {
    let semana: [DiaDeLaSemana]

    var body: some View {
        Repisa(dias: semana.map { ($0.letra, CGFloat($0.altura), $0.hablado) }, alto: 120) { i in
            UnevenRoundedRectangle(topLeadingRadius: 3, topTrailingRadius: 3).fill(ColoresDeLibros.semana[i])
        }
    }
}

/// La repisa del primer día, con el hueco de cada libro.
struct RepisaVacia: View {
    private let huecos: [(String, CGFloat, String)] = [
        ("L", 0.66, ""), ("M", 0.88, ""), ("X", 0.57, ""), ("J", 1, ""), ("V", 0.78, ""), ("S", 0.47, ""), ("D", 0.71, ""),
    ]

    var body: some View {
        Repisa(dias: huecos, alto: 84) { _ in
            RoundedRectangle(cornerRadius: 2)
                .strokeBorder(Color(.tenue), style: StrokeStyle(lineWidth: 2, dash: [6, 4]))
                .padding(.horizontal, 1)
        }
        .accessibilityHidden(true)
    }
}

private struct Repisa<Libro: View>: View {
    let dias: [(letra: String, altura: CGFloat, hablado: String)]
    let alto: CGFloat
    @ViewBuilder let libro: (Int) -> Libro

    var body: some View {
        HStack(spacing: 0) {
            ForEach(dias.indices, id: \.self) { i in
                VStack(spacing: 0) {
                    libro(i)
                        .frame(height: alto * dias[i].altura)
                        .frame(height: alto, alignment: .bottom)
                    ColoresDeLibros.repisa.frame(height: 9)
                    Text(dias[i].letra)
                        .font(.subheadline.bold())
                        .lineLimit(1)
                        .minimumScaleFactor(0.5)
                        .padding(.top, 5)
                }
                .frame(maxWidth: .infinity)
                .accessibilityElement()
                .accessibilityLabel(dias[i].hablado)
            }
        }
    }
}
