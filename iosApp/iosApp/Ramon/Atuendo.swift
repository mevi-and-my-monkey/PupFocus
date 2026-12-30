import SharedLogic
import SwiftUI

extension EnvironmentValues {
    /// La ropa que Ramón lleva en toda la app. Solo se le ve sentado: en sus otras poses la imagen es fija.
    @Entry var atuendo = soloPaliacate
}

private let soloPaliacate = Atuendo(cuello: "paliacate", lentes: false, gorro: false)
