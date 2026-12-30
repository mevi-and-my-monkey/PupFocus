import SwiftUI

/// La tarjeta de la pantalla de bloqueo. En el diseño es del mismo color de día y de noche.
struct TarjetaDelTiempo: View {
    let tarjeta: AtributosDelTiempo.Tarjeta

    var body: some View {
        VStack(spacing: 10) {
            HStack(spacing: 12) {
                Retrato(dormido: tarjeta.ramonDuerme, lado: 52)
                VStack(alignment: .leading, spacing: 0) {
                    Text(tarjeta.titulo).font(.headline)
                    Text(tarjeta.detalle).font(.subheadline)
                    if case let .corriendo(_, hasta) = tarjeta.reloj {
                        Text(hasta).font(.footnote).foregroundStyle(Color.tenueDelPapel)
                    }
                }
                .lineLimit(1)
                .minimumScaleFactor(0.8)
                .frame(maxWidth: .infinity, alignment: .leading)
                Cuenta(reloj: tarjeta.reloj)
                    .font(.custom("YoungSerif-Regular", size: 38))
                    .frame(maxWidth: 116, alignment: .trailing)
            }
            Avance(reloj: tarjeta.reloj)
            Botones(botones: tarjeta.botones, fondo: .botonDelPapel, letra: .tintaDelPapel)
        }
        .foregroundStyle(Color.tintaDelPapel)
        .padding(14)
        // El tinte del sistema se mezcla con el fondo de pantalla; así el color es el del diseño.
        .background(Color.papel)
        // Una Live Activity mide como mucho 160 puntos: con letra más grande se cortarían los botones.
        .dynamicTypeSize(...DynamicTypeSize.xLarge)
    }
}

struct Retrato: View {
    let dormido: Bool
    let lado: CGFloat

    var body: some View {
        Image(dormido ? "retrato_dormido" : "retrato_paliacate")
            .resizable()
            .scaledToFill()
            // La cara está arriba; dormido, abajo.
            .frame(width: lado, height: lado, alignment: dormido ? .bottom : .top)
            .clipShape(.rect(cornerRadius: lado * 0.2))
            .accessibilityHidden(true)
    }
}

/// Lo que falta. Lo cuenta iOS a partir de la hora de fin.
struct Cuenta: View {
    let reloj: AtributosDelTiempo.Reloj?

    var body: some View {
        Group {
            switch reloj {
            case let .corriendo(tramo, _):
                Text(timerInterval: tramo, countsDown: true, showsHours: false)
            case let .detenido(texto, hablado, _):
                Text(texto).accessibilityLabel(hablado)
            case nil:
                EmptyView()
            }
        }
        .multilineTextAlignment(.trailing)
        .lineLimit(1)
        .minimumScaleFactor(0.6)
    }
}

private struct Avance: View {
    let reloj: AtributosDelTiempo.Reloj?

    var body: some View {
        Group {
            switch reloj {
            case let .corriendo(tramo, _):
                ProgressView(timerInterval: tramo, countsDown: false) { EmptyView() } currentValueLabel: { EmptyView() }
            case let .detenido(_, _, avance):
                ProgressView(value: avance)
            case nil:
                EmptyView()
            }
        }
        .tint(.naranjaDelPaliacate)
        .accessibilityHidden(true)
    }
}

struct Botones: View {
    let botones: [AtributosDelTiempo.Boton]
    let fondo: Color
    let letra: Color

    var body: some View {
        if !botones.isEmpty {
            HStack(spacing: 8) {
                ForEach(botones, id: \.accion) { boton in
                    Button(intent: TocarElTiempo(accion: boton.accion)) {
                        Text(boton.texto)
                            .font(.subheadline.bold())
                            .lineLimit(1)
                            .minimumScaleFactor(0.8)
                            .padding(.horizontal, 6)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(fondo, in: .rect(cornerRadius: 14))
                    }
                    .buttonStyle(.plain)
                    .foregroundStyle(letra)
                }
            }
        }
    }
}

extension Color {
    static let papel = Color(fijo: 0xFFF8EA)
    static let botonDelPapel = Color(fijo: 0xF0DEC6)
    static let tintaDelPapel = Color(fijo: 0x2B1D18)
    static let tenueDelPapel = Color(fijo: 0x6B4630)
    static let naranjaDelPaliacate = Color(fijo: 0xD9772F)
}
