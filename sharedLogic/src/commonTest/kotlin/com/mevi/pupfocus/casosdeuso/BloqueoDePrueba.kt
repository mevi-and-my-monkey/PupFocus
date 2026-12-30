package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.bloqueo.PantallaDeBloqueo
import com.mevi.pupfocus.dominio.ciclo.Ciclo

class BloqueoDePrueba : PantallaDeBloqueo {
    var ciclo: Ciclo? = null
        private set

    var hora = 0L
        private set

    override fun mostrar(ciclo: Ciclo?, ahora: Long) {
        this.ciclo = ciclo
        hora = ahora
    }
}
