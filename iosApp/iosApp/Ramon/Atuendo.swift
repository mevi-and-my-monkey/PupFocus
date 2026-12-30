import SharedLogic
import SwiftUI

extension EnvironmentValues {
    /// La ropa que Ramón lleva en toda la app. Se le ve sentado y al concentrarse; dormido, celebrando y saludando la imagen es fija.
    @Entry var atuendo = soloPaliacate
}

private let soloPaliacate = Atuendo(cuello: "paliacate", lentes: false, gorro: false)
