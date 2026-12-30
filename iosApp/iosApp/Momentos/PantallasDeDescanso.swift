import SharedLogic
import SwiftUI

struct PantallaDescansoCorto: View {
    let estado: EstadoDescansoCorto
    let alSaltar: () -> Void

    var body: some View {
        Descanso(titulo: "Descanso corto", tiempo: estado.tiempo, tamanoDeRamon: CGSize(width: 300, height: 206)) {
            RamonDuerme()
        } mensaje: {
            VStack(alignment: .leading, spacing: 2) {
                Text(estado.sigue).font(.title3.bold())
                Text("Respira hondo. Ramón ya se durmió.")
            }
        } botones: {
            BotonPrincipal(texto: "Saltar descanso", accion: alSaltar)
        }
    }
}

struct PantallaDescansoLargo: View {
    let estado: EstadoDescansoLargo
    let alEmpezarOtro: () -> Void
    let alTerminar: () -> Void

    var body: some View {
        Descanso(
            titulo: "Descanso largo", tiempo: estado.tiempo,
            tamanoDeRamon: RamonEnSuCama.tamano, huellas: Int(estado.sesiones)
        ) {
            RamonEnSuCama()
        } mensaje: {
            VStack(alignment: .leading, spacing: 2) {
                Text("¡Completaste el ciclo!").font(.title3.bold())
                Text("Al acabar el descanso no empieza nada solo. Tú decides si seguimos.")
            }
        } botones: {
            BotonPrincipal(texto: "Empezar otro ciclo", accion: alEmpezarOtro)
            BotonDeTexto(texto: "Terminar por hoy", accion: alTerminar)
        }
    }
}

/// Todo verde, con Ramón dormido en medio. Con menos espacio, Ramón se encoge.
private struct Descanso<Ramon: View, Mensaje: View, Botones: View>: View {
    let titulo: String
    let tiempo: Tiempo
    let tamanoDeRamon: CGSize
    var huellas = 0
    @ViewBuilder let ramon: () -> Ramon
    @ViewBuilder let mensaje: () -> Mensaje
    @ViewBuilder let botones: () -> Botones

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ViewThatFits(in: .horizontal) {
                HStack {
                    encabezado
                    Spacer()
                    Huellas(cuantas: huellas)
                }
                VStack(alignment: .leading) {
                    encabezado
                    Huellas(cuantas: huellas)
                }
            }
            Temporizador(tiempo: tiempo).layoutPriority(2)
            GeometryReader { espacio in
                let escala = min(1, espacio.size.height / tamanoDeRamon.height)
                ramon()
                    .frame(width: tamanoDeRamon.width, height: tamanoDeRamon.height)
                    .scaleEffect(escala)
                    .position(x: espacio.size.width / 2, y: espacio.size.height / 2 - 8)
            }
            .frame(minHeight: 70)
            // Con letra muy grande el texto se desliza; los botones siempre quedan a la vista.
            ViewThatFits(in: .vertical) {
                texto
                ScrollView { texto }
            }
            .layoutPriority(1)
            VStack(spacing: 8, content: botones)
                .frame(maxWidth: .infinity)
                .padding(.top, 16)
        }
        .foregroundStyle(Color(.crema))
        .padding(.horizontal, 24)
        .padding(.top, 12)
        .padding(.bottom, 8)
        .background(Color(.verde).ignoresSafeArea())
        .barraClara()
        .sinPestanas()
    }

    private var texto: some View {
        mensaje()
            .fixedSize(horizontal: false, vertical: true)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var encabezado: some View {
        Text(titulo)
            .font(.body.weight(.medium))
            .lineLimit(1)
            .minimumScaleFactor(0.6)
            .accessibilityAddTraits(.isHeader)
    }
}

private struct Huellas: View {
    let cuantas: Int

    var body: some View {
        HStack(spacing: 6) {
            ForEach(0 ..< cuantas, id: \.self) { _ in Image(systemName: "pawprint.fill") }
        }
        .foregroundStyle(Color(.naranja))
        .accessibilityElement()
        .accessibilityLabel("\(cuantas) sesiones del ciclo")
        .accessibilityHidden(cuantas == 0)
    }
}

#Preview("Corto") {
    PantallaDescansoCorto(
        estado: EstadoDescansoCorto(tiempo: TiempoKt.tiempoDe(faltanMs: 252_000), sigue: "Sigue la sesión 2 de 4"),
        alSaltar: {}
    )
}

#Preview("Largo") {
    PantallaDescansoLargo(
        estado: EstadoDescansoLargo(tiempo: TiempoKt.tiempoDe(faltanMs: 872_000), sesiones: 4),
        alEmpezarOtro: {}, alTerminar: {}
    )
}
