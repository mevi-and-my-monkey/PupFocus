import SharedLogic
import SwiftUI

/// Los tres pasos se recorren con el dedo; el panel verde se queda en su lugar y cambia de contenido.
struct PantallaDePasos: View {
    let estado: EstadoPasos
    let alIrA: (Paso) -> Void
    let alSeguir: () -> Void
    let alSaltar: () -> Void
    let alTerminar: (String) -> Void

    @Environment(\.dynamicTypeSize) private var letra
    @Environment(\.accessibilityReduceMotion) private var reducirMovimiento
    @FocusState private var escribiendo: Bool
    @State private var nombre = ""
    /// La página a la vista. Es aparte del estado para que un cambio a medio deslizar no la regrese.
    @State private var pagina = Paso.ramon

    /// Las páginas siguen un poco debajo del panel, para verse en sus esquinas redondas.
    private let bajoElPanel: CGFloat = 26

    var body: some View {
        GeometryReader { pantalla in
            VStack(spacing: 0) {
                paginas.padding(.bottom, -bajoElPanel)
                if letra.isAccessibilitySize {
                    ScrollView { panel }
                        .scrollBounceBehavior(.basedOnSize)
                        .frame(height: pantalla.size.height * 0.55)
                        .panelInferior()
                } else {
                    panel.panelInferior()
                }
            }
        }
        .background(Color(.pared).ignoresSafeArea())
        .onAppear { nombre = estado.nombre }
        .onChange(of: pagina) { if pagina != estado.paso { alIrA(pagina) } }
        .onChange(of: estado.paso, initial: true) {
            if estado.paso != .casa { escribiendo = false }
            if pagina != estado.paso { withAnimation(reducirMovimiento ? nil : .default) { pagina = estado.paso } }
        }
    }

    private var paginas: some View {
        TabView(selection: $pagina) {
            hoja("Él es\nRamón", tamano: 47) { RamonEnSuCirculo.paso }.tag(Paso.ramon)
            hoja("Tú te concentras, él te cuida el tiempo") {
                SesionesDeMuestra(tramos: estado.tramos)
            }
            .tag(Paso.tiempo)
            hoja("Cada sesión llena su casa") { EscenaDelLugar(habitacion: estado.casa) }.tag(Paso.casa)
        }
        .tabViewStyle(.page(indexDisplayMode: .never))
    }

    private func hoja(
        _ titulo: String, tamano: CGFloat = 32, @ViewBuilder escena: () -> some View
    ) -> some View {
        VStack(spacing: 12) {
            TituloDePaso(texto: titulo, tamano: tamano)
                .padding(.horizontal, 24)
                .padding(.top, 12)
            escena()
        }
        .padding(.bottom, bajoElPanel)
    }

    private var panel: some View {
        VStack(spacing: 14) {
            Puntos(actual: Int(estado.paso.ordinal) - 1, total: Paso.entries.count - 1) { alIrA(Paso.entries[$0 + 1]) }
            switch estado.paso {
            case .casa:
                pregunta
                BotonPrincipal(texto: "Listo") { alTerminar(nombre) }
            default:
                Text(estado.paso == .tiempo ? estado.explicacionDelTiempo : explicacionDeRamon)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
                VStack(spacing: 4) {
                    BotonPrincipal(texto: "Siguiente", accion: alSeguir)
                    BotonDeTexto(texto: "Saltar", accion: alSaltar)
                }
            }
        }
        .foregroundStyle(Color(.crema))
        .padding(.horizontal, 24)
        .padding(.top, 12)
        .padding(.bottom, 8)
    }

    private let explicacionDeRamon = "Va a estar contigo mientras te concentras. Si tú descansas, él también."

    private var pregunta: some View {
        VStack(alignment: .leading, spacing: 8) {
            // El campo ya lo dice.
            Text("¿Cómo te llamas?").font(.headline).accessibilityHidden(true)
            TextField("¿Cómo te llamas?", text: $nombre, prompt: Text("Tu nombre").foregroundStyle(Color(fijo: 0x757575)))
                .textContentType(.givenName)
                .textInputAutocapitalization(.words)
                .submitLabel(.done)
                .focused($escribiendo)
                .onSubmit { alTerminar(nombre) }
                .foregroundStyle(Color(.tinta))
                .tint(Color(.tinta))
                .padding(.horizontal, 16)
                .frame(minHeight: 50)
                .background(.white, in: .rect(cornerRadius: 14))
        }
    }
}

/// Los puntos de Apple, que también se tocan y se leen con VoiceOver.
private struct Puntos: UIViewRepresentable {
    let actual: Int
    let total: Int
    let alCambiar: (Int) -> Void

    func makeUIView(context: Context) -> UIPageControl {
        let puntos = UIPageControl()
        puntos.pageIndicatorTintColor = UIColor(Color(fijo: 0x6FA892))
        puntos.currentPageIndicatorTintColor = UIColor(Color(.durazno))
        puntos.addTarget(context.coordinator, action: #selector(Coordinador.cambio), for: .valueChanged)
        return puntos
    }

    func updateUIView(_ puntos: UIPageControl, context: Context) {
        context.coordinator.alCambiar = alCambiar
        puntos.numberOfPages = total
        puntos.currentPage = actual
    }

    func makeCoordinator() -> Coordinador { Coordinador(alCambiar) }

    @MainActor
    final class Coordinador: NSObject {
        var alCambiar: (Int) -> Void

        init(_ alCambiar: @escaping (Int) -> Void) { self.alCambiar = alCambiar }

        @objc func cambio(_ puntos: UIPageControl) { alCambiar(puntos.currentPage) }
    }
}
