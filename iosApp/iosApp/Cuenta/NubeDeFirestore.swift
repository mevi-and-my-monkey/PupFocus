import FirebaseFirestore
import SharedLogic

/// La copia en Firestore: cuentas/{id}/partes/{clave}, con un solo campo de texto.
/// Siempre habla con el servidor y no guarda nada aparte: lo del teléfono ya está en su almacén.
/// Se escribe con transacciones porque sin internet fallan; lo demás se quedaría esperando sin avisar.
final class NubeDeFirestore: Nube {
    private static let texto = "texto"
    private let firestore: Firestore

    init() {
        firestore = Firestore.firestore()
        let ajustes = FirestoreSettings()
        ajustes.cacheSettings = MemoryCacheSettings()
        firestore.settings = ajustes
    }

    func leer(cuenta: String, alLeer: @escaping ([String: String], Falla?) -> Void) {
        partes(cuenta).getDocuments(source: .server) { todas, error in
            let textos = (todas?.documents ?? []).map { ($0.documentID, $0.get(Self.texto) as? String ?? "") }
            alLeer(Dictionary(uniqueKeysWithValues: textos), error?.falla)
        }
    }

    func guardar(cuenta: String, textos: [String: String], alTerminar: @escaping (Falla?) -> Void) {
        let partes = partes(cuenta)
        cambiar(alTerminar) { cambios in
            for (clave, texto) in textos { cambios.setData([Self.texto: texto], forDocument: partes.document(clave)) }
        }
    }

    func borrar(cuenta: String, alTerminar: @escaping (Falla?) -> Void) {
        partes(cuenta).getDocuments(source: .server) { [self] todas, error in
            guard let todas else { return alTerminar(error?.falla ?? .otra) }
            cambiar(alTerminar) { cambios in
                for parte in todas.documents { cambios.deleteDocument(parte.reference) }
            }
        }
    }

    private func cambiar(_ alTerminar: @escaping (Falla?) -> Void, _ accion: @escaping (Transaction) -> Void) {
        firestore.runTransaction({ cambios, _ in
            accion(cambios)
            return nil
        }, completion: { _, error in alTerminar(error?.falla) })
    }

    private func partes(_ cuenta: String) -> CollectionReference {
        firestore.collection("cuentas").document(cuenta).collection("partes")
    }
}

private extension Error {
    var falla: Falla {
        let error = self as NSError
        guard error.domain == FirestoreErrorDomain else { return .otra }
        switch FirestoreErrorCode.Code(rawValue: error.code) {
        case .unavailable, .deadlineExceeded: return .sinInternet
        default: return .otra
        }
    }
}
