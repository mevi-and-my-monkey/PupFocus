import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    @State private var inicio = ModeloInicio(presentador: Dependencias(almacen: AlmacenIos()).inicio)

    var body: some Scene {
        WindowGroup {
            PantallaPrincipal(inicio: inicio)
        }
    }
}
