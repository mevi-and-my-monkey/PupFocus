import AppIntents

struct TocarElTiempo: LiveActivityIntent {
    static let title: LocalizedStringResource = "Cambiar el tiempo en curso"
    static let isDiscoverable = false

    @Parameter(title: "Acción") var accion: String
    @Dependency private var botones: BotonesDelTiempo

    init() {}
    init(accion: String) { self.accion = accion }

    func perform() async throws -> some IntentResult {
        await botones.alTocar(accion)
        return .result()
    }
}

struct BotonesDelTiempo: Sendable {
    let alTocar: @MainActor @Sendable (String) async -> Void
}
