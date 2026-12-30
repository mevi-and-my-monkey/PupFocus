package com.mevi.pupfocus.presentacion.rincon

import com.mevi.pupfocus.casosdeuso.ArregloDelRincon
import com.mevi.pupfocus.casosdeuso.RegistroDeSesiones
import com.mevi.pupfocus.dominio.premios.Lugar
import com.mevi.pupfocus.dominio.premios.abierto
import com.mevi.pupfocus.presentacion.texto.contar

/** Muestra un lugar a la vez; también se pueden visitar los cerrados. */
class PresentadorRincon(private val arreglo: ArregloDelRincon, private val registro: RegistroDeSesiones) {
    private var lugar = Lugar.entries.first()

    fun estado(): EstadoRincon {
        val sesiones = registro.contadas()
        val puestos = arreglo.objetosPuestos()
        val cerrado = !abierto(lugar, sesiones)
        val objetos = objetosDe(lugar)
        val dibujados = objetos.map { it.id }.filter { cerrado || it in puestos }
        return EstadoRincon(
            habitacion = Habitacion(
                lugar = lugar,
                detras = dibujados - DELANTE_DE_RAMON,
                // Sin Ramón no hay a quién tapar.
                delante = dibujados.filter { it == DELANTE_DE_RAMON && !cerrado },
                cerrada = cerrado,
            ),
            nombre = lugar.nombre(),
            detalle = when {
                cerrado -> if (lugar.esFemenino) "Cerrada" else "Cerrado"
                else -> "${objetos.count { it.sesion <= sesiones }} de ${objetos.size} objetos"
            },
            hayAnterior = vecino(-1) != null,
            haySiguiente = vecino(1) != null,
            panel = if (cerrado) cerrado(sesiones) else abierto(sesiones, puestos),
        )
    }

    fun irAlAnterior() = mover(-1)
    fun irAlSiguiente() = mover(1)
    fun ponerOQuitar(objeto: String) = arreglo.ponerOQuitar(objeto)

    private fun mover(pasos: Int) {
        lugar = vecino(pasos) ?: lugar
    }

    private fun vecino(pasos: Int): Lugar? = Lugar.entries.getOrNull(lugar.ordinal + pasos)

    private fun abierto(sesiones: Int, puestos: Set<String>) = LugarAbierto(
        enCasillas(lugar).map {
            Opcion(
                id = it.id,
                nombre = it.nombre,
                puesto = it.id in puestos,
                falta = (it.sesion - sesiones).takeIf { faltan -> faltan > 0 }?.let(::sesionesDe),
            )
        },
    )

    private fun cerrado(sesiones: Int): LugarCerrado {
        val anterior = checkNotNull(vecino(-1)) { "El primer lugar siempre está abierto" }
        val faltan = objetosDe(anterior).filter { it.sesion > sesiones }.sortedBy { it.sesion }
        val siguiente = faltan.first()
        val cuando = "${siguiente.conArticulo()}, en ${sesionesDe(siguiente.sesion - sesiones)}."
        val cuantos = if (faltan.size == 1) {
            "Te falta 1 objeto: $cuando"
        } else {
            "Te faltan ${faltan.size} objetos. El siguiente es $cuando"
        }
        return LugarCerrado(
            explicacion = "Completa ${anterior.conArticulo()} para ${if (lugar.esFemenino) "abrirla" else "abrirlo"}. $cuantos",
            boton = "Ver ${anterior.conArticulo()}",
        )
    }

    private fun sesionesDe(cantidad: Int) = contar(cantidad.toLong(), "sesión", "sesiones")
}
