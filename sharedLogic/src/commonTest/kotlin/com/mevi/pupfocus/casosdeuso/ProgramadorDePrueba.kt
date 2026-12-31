package com.mevi.pupfocus.casosdeuso

import com.mevi.pupfocus.dominio.avisos.Aviso
import com.mevi.pupfocus.dominio.avisos.ProgramadorDeAvisos

class ProgramadorDePrueba : ProgramadorDeAvisos {
    var avisos = emptyList<Aviso>()
        private set

    override fun programar(avisos: List<Aviso>) {
        this.avisos = avisos
    }
}
