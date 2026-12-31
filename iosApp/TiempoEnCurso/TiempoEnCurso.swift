import ActivityKit
import SwiftUI
import WidgetKit

@main
struct Extension: WidgetBundle {
    var body: some Widget { TiempoEnCurso() }
}

struct TiempoEnCurso: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: AtributosDelTiempo.self) { contexto in
            TarjetaDelTiempo(tarjeta: contexto.state.tarjeta(vencida: contexto.isStale))
        } dynamicIsland: { contexto in
            let tarjeta = contexto.state.tarjeta(vencida: contexto.isStale)
            return DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    Retrato(dormido: tarjeta.ramonDuerme, lado: 48)
                }
                DynamicIslandExpandedRegion(.center) {
                    VStack(alignment: .leading) {
                        Text(tarjeta.titulo).font(.headline)
                        Text(tarjeta.detalle).font(.subheadline).foregroundStyle(.secondary)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                DynamicIslandExpandedRegion(.trailing) {
                    Cuenta(reloj: tarjeta.reloj)
                        .font(.custom("YoungSerif-Regular", size: 30))
                        .frame(maxWidth: 96, maxHeight: .infinity, alignment: .trailing)
                }
                DynamicIslandExpandedRegion(.bottom) {
                    Botones(botones: tarjeta.botones, fondo: .white.opacity(0.18), letra: .white)
                }
            } compactLeading: {
                Retrato(dormido: tarjeta.ramonDuerme, lado: 24)
            } compactTrailing: {
                Cuenta(reloj: tarjeta.reloj).font(.callout.monospacedDigit().bold()).frame(maxWidth: 48)
            } minimal: {
                Retrato(dormido: tarjeta.ramonDuerme, lado: 24)
            }
            .keylineTint(.naranjaDelPaliacate)
        }
    }
}
