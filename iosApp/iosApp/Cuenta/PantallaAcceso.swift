import SharedLogic
import SwiftUI

struct PantallaAcceso: View {
    let estado: EstadoAcceso
    let alMandar: (_ correo: String, _ contrasena: String, _ repetida: String) -> Void
    let alEntrarCon: (SharedLogic.Acceso) -> Void
    let alOlvidar: (_ correo: String) -> Void
    let alCambiarDeModo: () -> Void
    let alCerrarAviso: () -> Void

    private enum Campo { case correo, contrasena, repetida }

    @FocusState private var foco: Campo?
    @State private var correo = ""
    @State private var contrasena = ""
    @State private var repetida = ""
    @State private var visible = false

    private var creando: Bool { estado.modo == .crear }

    var body: some View {
        Form {
            Section { Encabezado(titulo: estado.titulo, explicacion: estado.explicacion) }
                .listRowBackground(Color.clear)
                .listRowInsets(EdgeInsets(top: 0, leading: 4, bottom: 0, trailing: 0))

            seccionDeCorreo
            seccionDeContrasena

            Section {
                BotonPrincipal(texto: estado.boton, color: Color(.accion), letra: .white, accion: mandar)
                    .opacity(estado.esperando ? 0 : 1)
                    .overlay { if estado.esperando { ProgressView().accessibilityLabel("Un momento") } }
            } footer: {
                problema(nil)
            }
            .sinRenglon()

            Section {
                ForEach(estado.accesos, id: \.acceso) { opcion in
                    BotonPrincipal(texto: opcion.nombre, color: Color(.hoja), letra: Color(.texto)) {
                        alEntrarCon(opcion.acceso)
                    }
                }
            } header: {
                if !estado.accesos.isEmpty {
                    Text(estado.oCon).textCase(nil).foregroundStyle(Color(.texto)).frame(maxWidth: .infinity)
                }
            } footer: {
                cambio
            }
            .sinRenglon()
        }
        .disabled(estado.esperando)
        .foregroundStyle(Color(.texto))
        .scrollContentBackground(.hidden)
        .scrollDismissesKeyboard(.interactively)
        .background(Color(.pared).ignoresSafeArea())
        .navigationBarTitleDisplayMode(.inline)
        .alert(
            estado.aviso?.titulo ?? "", isPresented: Binding(get: { estado.aviso != nil }, set: { _ in alCerrarAviso() }),
            presenting: estado.aviso
        ) { _ in
            Button("Listo") {}
        } message: { Text($0.texto) }
        .onChange(of: estado.modo) { repetida = "" }
        // VoiceOver lee el problema en cuanto aparece.
        .onChange(of: estado.problema?.texto) {
            if let texto = estado.problema?.texto { AccessibilityNotification.Announcement(texto).post() }
        }
    }

    private var seccionDeCorreo: some View {
        Section {
            TextField("Correo", text: $correo, prompt: ayuda("nombre@correo.com"))
                .accessibilityLabel("Correo")
                .textContentType(.username)
                .keyboardType(.emailAddress)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .submitLabel(.next)
                .focused($foco, equals: .correo)
                .onSubmit { foco = .contrasena }
        } header: {
            etiqueta("Correo")
        } footer: {
            problema(.correo)
        }
        .listRowBackground(Color(.hoja))
    }

    private var seccionDeContrasena: some View {
        Section {
            contrasena("Contraseña", $contrasena, ayuda: estado.ayudaDeContrasena)
                .submitLabel(creando ? .next : .go)
                .focused($foco, equals: .contrasena)
                .onSubmit { if creando { foco = .repetida } else { mandar() } }
            if creando {
                contrasena("Escríbela otra vez", $repetida, ayuda: "Escríbela otra vez")
                    .submitLabel(.go)
                    .focused($foco, equals: .repetida)
                    .onSubmit(mandar)
            }
        } header: {
            HStack {
                etiqueta("Contraseña")
                Spacer()
                Button(visible ? "Ocultar" : "Mostrar") { visible.toggle() }
                    .font(.subheadline.bold())
                    .textCase(nil)
                    .tint(Color(.texto))
                    .accessibilityLabel(visible ? "Ocultar contraseña" : "Mostrar contraseña")
            }
        } footer: {
            VStack(alignment: .leading, spacing: 10) {
                problema(.contrasena)
                problema(.repetida)
                if !creando {
                    Button("¿Olvidaste tu contraseña?") { foco = nil; alOlvidar(correo) }
                        .font(.subheadline.bold())
                        .tint(Color(.texto))
                }
            }
        }
        .listRowBackground(Color(.hoja))
    }

    @ViewBuilder
    private func contrasena(_ nombre: String, _ texto: Binding<String>, ayuda: String) -> some View {
        Group {
            if visible {
                TextField(nombre, text: texto, prompt: self.ayuda(ayuda))
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
            } else {
                SecureField(nombre, text: texto, prompt: self.ayuda(ayuda))
            }
        }
        .accessibilityLabel(nombre)
        .textContentType(creando ? .newPassword : .password)
    }

    private var cambio: some View {
        ViewThatFits(in: .horizontal) {
            HStack(spacing: 6) { preguntaDeCambio }
            VStack(spacing: 6) { preguntaDeCambio }
        }
        .font(.body)
        .foregroundStyle(Color(.texto))
        .frame(maxWidth: .infinity)
        .padding(.top, 12)
    }

    @ViewBuilder
    private var preguntaDeCambio: some View {
        Text(estado.preguntaDeCambio)
        Button(action: alCambiarDeModo) { Text(estado.botonDeCambio).bold().underline() }.tint(Color(.texto))
    }

    private func etiqueta(_ texto: String) -> some View {
        Text(texto).font(.subheadline.bold()).textCase(nil).foregroundStyle(Color(.texto))
    }

    private func ayuda(_ texto: String) -> Text { Text(texto).foregroundStyle(Color(.tenue)) }

    @ViewBuilder
    private func problema(_ campo: CampoDeAcceso?) -> some View {
        if let problema = estado.problema, problema.campo == campo {
            Text(problema.texto).font(.subheadline.bold()).foregroundStyle(Color(.alerta))
        }
    }

    private func mandar() {
        foco = nil
        alMandar(correo, contrasena, repetida)
    }
}

/// Ramón con corbata, junto al título.
private struct Encabezado: View {
    let titulo: String
    let explicacion: String

    @Environment(\.dynamicTypeSize) private var letra

    var body: some View {
        HStack(alignment: .bottom, spacing: 8) {
            VStack(alignment: .leading, spacing: 8) {
                TituloDePaso(texto: titulo, tamano: 36)
                Text(explicacion).fixedSize(horizontal: false, vertical: true)
            }
            .frame(maxHeight: .infinity, alignment: .top)
            if !letra.isAccessibilitySize {
                RamonSentado()
                    .frame(width: 104, height: 104 / 0.596)
                    .environment(\.atuendo, Atuendo(cuello: "corbata", lentes: false, gorro: false))
            }
        }
    }
}

private extension View {
    /// Un botón que se ve suelto, sin el fondo de los renglones.
    func sinRenglon() -> some View {
        listRowBackground(Color.clear).listRowInsets(EdgeInsets()).listRowSeparator(.hidden)
    }
}
