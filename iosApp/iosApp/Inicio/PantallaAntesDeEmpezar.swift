import SharedLogic
import SwiftUI

struct PantallaAntesDeEmpezar: View {
    let estado: EstadoAntesDeEmpezar
    let alElegirActividad: (Actividad) -> Void
    let alRestar: () -> Void
    let alSumar: () -> Void
    let alEmpezar: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            ViewThatFits(in: .vertical) {
                VStack(spacing: 0) {
                    opciones
                    EscenaDeRamon(encuadre: .antesDeEmpezar).frame(minHeight: 100)
                }
                // Con letra muy grande no cabe todo: las opciones se deslizan.
                ScrollView { opciones }
            }
            arranque
        }
        .background(Color(.pared).ignoresSafeArea())
    }

    private var opciones: some View {
        VStack(alignment: .leading, spacing: 20) {
            titulo
            actividades
            minutos
        }
        .padding(.horizontal, 24)
        .padding(.top, 12)
    }

    private var titulo: some View {
        Text("¿En qué te vas a concentrar?")
            .font(.custom("YoungSerif-Regular", size: 32, relativeTo: .largeTitle))
            .fixedSize(horizontal: false, vertical: true)
            .foregroundStyle(Color(.texto))
            .accessibilityAddTraits(.isHeader)
    }

    private var actividades: some View {
        Picker("Actividad", selection: actividadElegida) {
            ForEach(estado.actividades, id: \.actividad) { opcion in
                Text(opcion.nombre).tag(opcion.actividad)
            }
        }
        .pickerStyle(.segmented)
        .controlSize(.large)
    }

    private var actividadElegida: Binding<Actividad> {
        Binding(
            get: { estado.actividades.first { $0.elegida }?.actividad ?? .estudiar },
            set: { alElegirActividad($0) }
        )
    }

    private var minutos: some View {
        Stepper {
            Text("\(estado.minutos) \(Text("min").font(.custom("YoungSerif-Regular", size: 28, relativeTo: .title)))")
                .font(.custom("YoungSerif-Regular", size: 56, relativeTo: .largeTitle))
                .lineLimit(1)
                .minimumScaleFactor(0.4)
                .foregroundStyle(Color(.texto))
                .accessibilityLabel("\(estado.minutos) minutos")
        } onIncrement: {
            if estado.puedeSumar { alSumar() }
        } onDecrement: {
            if estado.puedeRestar { alRestar() }
        }
    }

    private var arranque: some View {
        VStack(spacing: 12) {
            Button(action: alEmpezar) {
                Text("Empezar")
                    .font(.headline)
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)
            .controlSize(.extraLarge)
            .tint(Color(.durazno))
            .foregroundStyle(Color(.tinta))
            Text("\(estado.resumen)\n\(EstadoInicioKt.terminasA(hora: hora))\(Text(hora).bold())")
                .font(.subheadline)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
                .foregroundStyle(Color(.crema))
        }
        .padding(.horizontal, 24)
        .padding(.top, 24)
        .padding(.bottom, 16)
        .panelInferior()
    }

    /// Con el formato de 12 o 24 horas del teléfono.
    private var hora: String {
        Date(timeIntervalSince1970: Double(estado.terminaEn) / 1000).formatted(date: .omitted, time: .shortened)
    }
}

#Preview {
    PantallaAntesDeEmpezar(
        estado: EstadoAntesDeEmpezar(
            actividades: [
                OpcionDeActividad(actividad: .estudiar, nombre: "Estudiar", elegida: true),
                OpcionDeActividad(actividad: .trabajar, nombre: "Trabajar", elegida: false),
                OpcionDeActividad(actividad: .leer, nombre: "Leer", elegida: false),
            ],
            minutos: 25, puedeRestar: true, puedeSumar: true,
            resumen: "4 sesiones con descansos de 5 min.", terminaEn: 0
        ),
        alElegirActividad: { _ in }, alRestar: {}, alSumar: {}, alEmpezar: {}
    )
}
