import FirebaseAuth
import FirebaseCore
import GoogleSignIn
import SharedLogic
import UIKit

/// Las cuentas en Firebase. Avisa en el hilo de la pantalla y recuerda la sesión sin internet.
final class CuentasDeFirebase: ServicioDeCuentas {
    private let firebase = Auth.auth()

    init() {
        // En español, como toda la app: así llega el correo para cambiar la contraseña.
        firebase.languageCode = "es"
    }

    func actual() -> Cuenta? {
        firebase.currentUser.map { Cuenta(id: $0.uid, correo: $0.email ?? "", nombre: $0.displayName ?? "") }
    }

    func crear(correo: String, contrasena: String, alTerminar: @escaping (Falla?) -> Void) {
        firebase.createUser(withEmail: correo, password: contrasena) { _, error in alTerminar(error?.falla) }
    }

    func entrar(correo: String, contrasena: String, alTerminar: @escaping (Falla?) -> Void) {
        firebase.signIn(withEmail: correo, password: contrasena) { _, error in alTerminar(error?.falla) }
    }

    func entrarCon(acceso: SharedLogic.Acceso, alTerminar: @escaping (Falla?) -> Void) {
        switch acceso {
        case .google: entrarConGoogle(alTerminar)
        // Apple está oculto: ver ACCESOS, en Cuenta.kt.
        default: alTerminar(.otra)
        }
    }

    /// Si el correo no tiene cuenta tampoco se dice, para no contárselo a cualquiera.
    func mandarCorreoDeContrasena(correo: String, alTerminar: @escaping (Falla?) -> Void) {
        firebase.sendPasswordReset(withEmail: correo) { error in
            alTerminar(error?.codigo == .userNotFound ? nil : error?.falla)
        }
    }

    func cerrar() {
        try? firebase.signOut()
        GIDSignIn.sharedInstance.signOut()
    }

    /// Al leer otra vez la cuenta, Firebase dice si la sesión ya no vale. Las dos horas son de su servidor.
    func revisarSesion(alTerminar: @escaping (Falla?, KotlinLong) -> Void) {
        guard let persona = firebase.currentUser else { return alTerminar(.entrarDeNuevo, 0) }
        persona.reload { error in
            if let error { return alTerminar(error.fallaDeLaSesion, 0) }
            persona.getIDTokenResult(forcingRefresh: true) { permiso, error in
                let segundos = permiso.map { $0.issuedAtDate.timeIntervalSince($0.authDate) } ?? 0
                alTerminar(error?.fallaDeLaSesion, KotlinLong(value: Int64(segundos * 1000)))
            }
        }
    }

    func borrar(alTerminar: @escaping (Falla?) -> Void) {
        guard let persona = firebase.currentUser else { return alTerminar(nil) }
        persona.delete { error in
            guard let error else {
                GIDSignIn.sharedInstance.signOut()
                return alTerminar(nil)
            }
            alTerminar(error.fallaDeLaSesion)
        }
    }

    private func entrarConGoogle(_ alTerminar: @escaping (Falla?) -> Void) {
        guard let pantalla = UIApplication.shared.pantallaALaVista, let cliente = FirebaseApp.app()?.options.clientID
        else { return alTerminar(.otra) }
        GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: cliente)
        GIDSignIn.sharedInstance.signIn(withPresenting: pantalla) { [firebase] resultado, error in
            guard let persona = resultado?.user, let permiso = persona.idToken?.tokenString else {
                return alTerminar((error as? GIDSignInError)?.code == .canceled ? .cancelado : .otra)
            }
            let credencial = GoogleAuthProvider.credential(
                withIDToken: permiso, accessToken: persona.accessToken.tokenString
            )
            firebase.signIn(with: credencial) { _, error in alTerminar(error?.falla) }
        }
    }
}

private extension Error {
    var codigo: AuthErrorCode? {
        let error = self as NSError
        return error.domain == AuthErrorDomain ? AuthErrorCode(rawValue: error.code) : nil
    }

    /// Por ejemplo, porque cambió su contraseña en otro teléfono.
    var fallaDeLaSesion: Falla {
        [.userTokenExpired, .invalidUserToken, .userNotFound, .userDisabled].contains(codigo) ? .entrarDeNuevo : falla
    }

    var falla: Falla {
        switch codigo {
        case .networkError: .sinInternet
        case .tooManyRequests: .muchosIntentos
        case .emailAlreadyInUse, .accountExistsWithDifferentCredential, .credentialAlreadyInUse: .correoOcupado
        case .weakPassword: .contrasenaDebil
        case .requiresRecentLogin: .entrarDeNuevo
        case .wrongPassword, .invalidCredential, .invalidEmail, .userNotFound, .userDisabled: .datosIncorrectos
        default: .otra
        }
    }
}

private extension UIApplication {
    /// La de hasta arriba, para que la ventana de Google salga encima de la hoja de la cuenta.
    var pantallaALaVista: UIViewController? {
        let escenas = connectedScenes.compactMap { $0 as? UIWindowScene }
        var pantalla = escenas.first { $0.activationState == .foregroundActive }?.keyWindow?.rootViewController
        while let encima = pantalla?.presentedViewController { pantalla = encima }
        return pantalla
    }
}
