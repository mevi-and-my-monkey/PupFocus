import SharedLogic
import SwiftUI

struct PantallaHistorial: View {
    let estado: EstadoHistorial
    let alFiltrar: (Actividad?) -> Void

    @Environment(\.dynamicTypeSize) private var letra

    var body: some View {
        List {
            Section {
                filtro
                    .listRowBackground(Color.clear)
                    .listRowInsets(EdgeInsets())
            }
            if estado.dias.isEmpty {
                Text("Aquí todavía no hay nada, y está bien.").listRowBackground(Color.clear)
            }
            ForEach(estado.dias, id: \.dia) { dia in
                Section {
                    ForEach(dia.bloques, id: \.inicio) { BloqueDeSesiones(bloque: $0) }
                } header: {
                    HStack {
                        Text(dia.nombre).font(.title3.bold())
                        Spacer()
                        Text(dia.total).font(.subheadline)
                    }
                    .foregroundStyle(Color(.texto))
                    .textCase(nil)
                    .accessibilityElement(children: .combine)
                    .accessibilityAddTraits(.isHeader)
                }
                .listRowBackground(Color(.hoja))
            }
        }
        .foregroundStyle(Color(.texto))
        .listSectionSpacing(.compact)
        .scrollContentBackground(.hidden)
        .background(Color(.pared).ignoresSafeArea())
        .navigationTitle("Historial")
    }

    @ViewBuilder
    private var filtro: some View {
        let opciones = Picker("Actividad", selection: Binding(
            get: { estado.filtros.first { $0.elegido }?.actividad },
            set: { alFiltrar($0) }
        )) {
            ForEach(estado.filtros, id: \.nombre) { Text($0.nombre).tag($0.actividad) }
        }
        // Las opciones en fila no crecen con la letra: con letra muy grande es un menú.
        if letra.isAccessibilitySize { opciones.pickerStyle(.menu) } else { opciones.pickerStyle(.segmented) }
    }
}

private struct BloqueDeSesiones: View {
    let bloque: BloqueDelHistorial

    var body: some View {
        ViewThatFits(in: .horizontal) {
            HStack(spacing: 12) {
                marca
                datos
                Spacer()
                duracion
            }
            .lineLimit(1)
            HStack(spacing: 12) {
                marca
                VStack(alignment: .leading) {
                    datos
                    duracion
                }
            }
        }
        .accessibilityElement(children: .combine)
    }

    private var marca: some View {
        RoundedRectangle(cornerRadius: 3).fill(ColoresDeLibros.de(bloque.actividad)).frame(width: 10, height: 34)
    }

    private var datos: some View {
        VStack(alignment: .leading) {
            Text(bloque.nombre).font(.headline)
            Text("\(horaLocal(bloque.inicio)), \(bloque.sesiones)").font(.subheadline)
        }
    }

    private var duracion: some View { Text(bloque.duracion).font(.headline) }
}
