package com.mevi.pupfocus.tema

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class Colores(
    val pared: Color,
    val texto: Color,
    val tenue: Color,
    val verde: Color,
    val verdeOscuro: Color,
    val sol: Color,
    val halo: Color,
    val raya: Color,
    val hoja: Color,
    val accion: Color,
    val inverso: Color,
    val sobreInverso: Color,
    val alerta: Color,
    val bien: Color,
    val interruptorSi: Color,
    val interruptorNo: Color,
)

val Dia = Colores(
    pared = Color(0xFFF4C9A3),
    texto = Color(0xFF2B1D18),
    tenue = Color(0xFF6B4630),
    verde = Color(0xFF1F4D45),
    verdeOscuro = Color(0xFF143A34),
    sol = Color(0xFFFFF3C9),
    halo = Color(0xFFFFE9A8),
    raya = Color(0xFFD9A67B),
    hoja = Color(0xFFFFF4E2),
    accion = Color(0xFF1F4D45),
    inverso = Color(0xFF2B1D18),
    sobreInverso = Color(0xFFFFFFFF),
    alerta = Color(0xFF8A3A1E),
    bien = Color(0xFF1F6A52),
    interruptorSi = Color(0xFF1F4D45),
    interruptorNo = Color(0xFF8A6A52),
)

val Noche = Colores(
    pared = Color(0xFF1D2742),
    texto = Color(0xFFFFF0DA),
    tenue = Color(0xFFB9BDD3),
    verde = Color(0xFF17403A),
    verdeOscuro = Color(0xFF0E2B28),
    sol = Color(0xFFF6EBC8),
    halo = Color(0xFF3A4670),
    raya = Color(0xFF3D4869),
    hoja = Color(0xFF2A3557),
    accion = Color(0xFF2F7566),
    inverso = Color(0xFFFFF0DA),
    sobreInverso = Color(0xFF2B1D18),
    alerta = Color(0xFFFFB59A),
    bien = Color(0xFF8FD8C0),
    interruptorSi = Color(0xFF4FA58E),
    interruptorNo = Color(0xFF5C678C),
)

// No cambian con el modo noche
val Durazno = Color(0xFFF4C9A3)
val Crema = Color(0xFFFFF4E2)
val Tinta = Color(0xFF2B1D18)
val Naranja = Color(0xFFF28C3A)
val Guinda = Color(0xFFA33A4B)
