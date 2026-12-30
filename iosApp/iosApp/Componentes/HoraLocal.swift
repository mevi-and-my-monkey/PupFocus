import Foundation

/// Escribe la hora con el formato de 12 o 24 horas del teléfono.
func horaLocal(_ milisegundos: Int64) -> String {
    Date(timeIntervalSince1970: Double(milisegundos) / 1000).formatted(date: .omitted, time: .shortened)
}
