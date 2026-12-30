package com.mevi.pupfocus.presentacion.cuenta

import com.mevi.pupfocus.Dependencias
import com.mevi.pupfocus.casosdeuso.BloqueoDePrueba
import com.mevi.pupfocus.casosdeuso.ProgramadorDePrueba
import com.mevi.pupfocus.datos.AlmacenEnMemoria
import com.mevi.pupfocus.datos.Nube
import com.mevi.pupfocus.datos.NubeDeMuestra
import com.mevi.pupfocus.dependenciasDePrueba
import com.mevi.pupfocus.dominio.ajustes.Medida
import com.mevi.pupfocus.dominio.ciclo.Actividad
import com.mevi.pupfocus.dominio.ciclo.MINUTO_MS
import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.dominio.cuenta.Falla
import com.mevi.pupfocus.presentacion.mediodia
import com.mevi.pupfocus.presentacion.pasos.Paso
import com.mevi.pupfocus.presentacion.progreso.ProgresoVacio
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CuentaTest {
    private val nube = NubeDeMuestra()
    private val almacen = AlmacenEnMemoria()
    private val programador = ProgramadorDePrueba()
    private val app = dependenciasDePrueba(almacen, programador, nube = nube)
    private val hoy = mediodia(20)

    private fun Dependencias.crear(correo: String = CORREO, clave: String = CLAVE, repetida: String = clave): Boolean {
        acceso.abrir(ModoDeAcceso.CREAR)
        return mandar(correo, clave, repetida, hoy)
    }

    private fun Dependencias.entrar(clave: String = CLAVE, ahora: Long = hoy): Boolean {
        acceso.abrir(ModoDeAcceso.ENTRAR)
        return mandar(CORREO, clave, "", ahora)
    }

    private fun Dependencias.mandar(correo: String, clave: String, repetida: String, ahora: Long): Boolean {
        var entro: Boolean? = null
        acceso.mandar(correo, clave, repetida, ahora) { entro = it }
        return assertNotNull(entro)
    }

    /** Una sesión de 25 minutos que termina a esa hora. */
    private fun Dependencias.hacerSesion(fin: Long) {
        control.empezar(Actividad.LEER, fin - 25 * MINUTO_MS)
        control.terminar(fin)
    }

    private fun Dependencias.conCuenta(ahora: Long = hoy) = assertIs<ConCuenta>(cuenta.estado(ahora))
    private fun Dependencias.valores() = conCuenta().datos.map { it.valor }

    @Test
    fun sinCuentaNoSeSubeNada() {
        app.hacerSesion(hoy)
        app.cuenta.guardarCopia(hoy) {}
        assertIs<SinCuenta>(app.cuenta.estado(hoy))
        assertTrue(nube.textos.isEmpty())
    }

    @Test
    fun alCrearLaCuentaSeSubeLoQueYaHabia() {
        app.pasos.listo("Sam")
        app.hacerSesion(hoy)
        assertTrue(app.crear())
        assertEquals(setOf("general", "sesiones-1970-01"), nube.textos[CORREO]?.keys)
        val estado = app.conCuenta()
        assertEquals("Sam" to CORREO, estado.nombre to estado.correo)
        assertEquals(EstadoDeLaCopia("Todo está guardado", "Última copia: hoy", hoy, guardada = true), estado.copia)
        assertEquals(listOf("1 día", "25 min", "1 objeto", "1 / 5"), app.valores())
        assertEquals("Última copia: ayer", app.conCuenta(mediodia(21)).copia.detalle)
    }

    @Test
    fun otroTelefonoJuntaLasSesionesYNoRepiteLosPasos() {
        app.pasos.listo("Sam")
        app.hacerSesion(mediodia(19))
        app.crear()
        app.cuenta.cerrarSesion()

        val otro = dependenciasDePrueba(nube = nube)
        otro.hacerSesion(hoy)
        assertTrue(otro.entrar())
        assertTrue(otro.pasos.estado().terminados)
        assertEquals("Sam", otro.conCuenta().nombre)
        assertEquals(listOf("2 días", "50 min", "1 objeto", "1 / 5"), otro.valores())

        app.entrar()
        assertEquals(otro.valores(), app.valores())
    }

    @Test
    fun losAjustesDeLaCuentaCambianLosAvisosPeroNoSuPermiso() {
        app.ajustes.ladrar(false, hoy)
        app.crear()
        app.cuenta.cerrarSesion()

        val avisos = ProgramadorDePrueba()
        val otro = dependenciasDePrueba(programador = avisos, nube = nube)
        otro.ajustes.avisar(true, hoy)
        otro.control.empezar(Actividad.LEER, hoy)
        val antes = avisos.avisos
        otro.entrar()
        assertTrue(otro.ajustes.estado(avisosPermitidos = true, telefonoDeNoche = false).avisos)
        assertTrue(antes.isNotEmpty() && avisos.avisos.size == antes.size && avisos.avisos != antes)
    }

    @Test
    fun cerrarSesionNoBorraNadaDelTelefono() {
        app.pasos.listo("Sam")
        app.hacerSesion(hoy)
        app.crear()
        app.cuenta.cerrarSesion()
        assertIs<SinCuenta>(app.cuenta.estado(hoy))
        assertFalse(app.progreso.estado(hoy) == ProgresoVacio)
        assertTrue(app.pasos.estado().terminados)
    }

    @Test
    fun sinInternetSeAvisaYDespuesSeSube() {
        app.crear()
        app.hacerSesion(hoy)
        nube.falla = Falla.SIN_INTERNET
        app.cuenta.guardarCopia(hoy) {}
        val copia = app.conCuenta().copia
        assertEquals("Sin internet", copia.titulo)
        assertTrue(copia.puedeReintentar)
        assertEquals(setOf("general"), nube.textos[CORREO]?.keys)

        nube.falla = null
        app.cuenta.guardarCopia(hoy) {}
        assertTrue(app.conCuenta().copia.guardada)
        assertEquals(setOf("general", "sesiones-1970-01"), nube.textos[CORREO]?.keys)
    }

    @Test
    fun borrarQuitaLaCuentaLaCopiaYLoDelTelefono() {
        app.pasos.listo("Sam")
        app.ajustes.sumar(Medida.FOCO)
        app.ajustes.avisar(true, hoy)
        app.hacerSesion(hoy)
        app.crear()
        app.control.empezar(Actividad.LEER, hoy)
        assertTrue(programador.avisos.isNotEmpty())

        app.cuenta.borrar(hoy) {}
        app.pasos.volverAEmpezar()
        assertIs<SinCuenta>(app.cuenta.estado(hoy))
        assertTrue(nube.textos.isEmpty())
        assertTrue(programador.avisos.isEmpty())
        assertNull(app.control.enCurso(hoy))
        assertEquals(ProgresoVacio, app.progreso.estado(hoy))
        assertEquals("25 min", app.ajustes.estado(true, false).medidas.first().texto)
        assertEquals(Paso.BIENVENIDA to false, app.pasos.estado().run { paso to terminados })
        assertFalse(almacen.valores.values.any { "Sam" in it || CORREO in it })
        assertFalse(app.entrar())
    }

    @Test
    fun siNoSePuedeBorrarNoSePierdeNada() {
        app.hacerSesion(hoy)
        app.crear()
        nube.falla = Falla.SIN_INTERNET
        app.cuenta.borrar(hoy) {}
        val estado = app.conCuenta()
        assertEquals("Para borrar tu cuenta necesitas internet.", estado.problema)
        assertFalse(estado.borrando)
        nube.falla = null
        app.cuenta.guardarCopia(hoy) {}
        assertEquals("1 objeto", app.valores()[2])
        assertTrue(app.conCuenta().copia.guardada)
    }

    @Test
    fun siHayQueEntrarDeNuevoLaCopiaSeVuelveASubir() {
        app.hacerSesion(hoy)
        app.crear()
        val copiado = nube.textos.toMap()
        nube.fallaAlBorrarLaCuenta = Falla.ENTRAR_DE_NUEVO
        app.cuenta.borrar(hoy) {}
        assertEquals("Por seguridad, cierra sesión, vuelve a entrar y borra tu cuenta.", app.conCuenta().problema)
        assertFalse(app.conCuenta().borrando)
        assertEquals(copiado, nube.textos.toMap())

        nube.fallaAlBorrarLaCuenta = null
        app.cuenta.cerrarSesion()
        assertTrue(app.entrar())
        app.cuenta.borrar(hoy) {}
        assertIs<SinCuenta>(app.cuenta.estado(hoy))
        assertTrue(nube.textos.isEmpty())
    }

    @Test
    fun siEntroHaceMuchoNoSeBorraNadaYSePideEntrar() {
        app.hacerSesion(hoy)
        app.crear()
        val copiado = nube.textos.toMap()
        nube.desdeQueEntro = 10 * MINUTO_MS
        app.cuenta.borrar(hoy) {}
        assertEquals("Por seguridad, cierra sesión, vuelve a entrar y borra tu cuenta.", app.conCuenta().problema)
        assertEquals(copiado, nube.textos.toMap())
    }

    @Test
    fun siLaSesionYaNoValiaNoSeBorraNadaYSeDice() {
        app.hacerSesion(hoy)
        app.crear()
        val copiado = nube.textos.toMap()
        nube.fallaDeLaSesion = Falla.ENTRAR_DE_NUEVO
        app.cuenta.borrar(hoy) {}
        val aviso = "Tu sesión se cerró y tu cuenta no se borró. Inicia sesión otra vez para borrarla."
        assertEquals(SinCuenta(aviso), app.cuenta.estado(hoy))
        assertEquals(copiado, nube.textos.toMap())

        nube.fallaDeLaSesion = null
        assertTrue(app.entrar())
        assertNull(app.conCuenta().problema)
        app.cuenta.cerrarSesion()
        assertEquals(SinCuenta("Tu avance vive solo en este teléfono."), app.cuenta.estado(hoy))
    }

    @Test
    fun borrarEsperaALaCopiaQueVaAMedias() {
        val lenta = NubeLenta(nube)
        val app = Dependencias(AlmacenEnMemoria(), ProgramadorDePrueba(), BloqueoDePrueba(), nube, lenta)
        app.crearSinEsperar()
        app.hacerSesion(hoy)
        lenta.responder()
        lenta.responder()
        assertTrue(CORREO in nube.textos)

        app.hacerSesion(hoy + 60 * MINUTO_MS)
        app.cuenta.guardarCopia(hoy) {}
        app.cuenta.borrar(hoy) {}
        assertTrue(app.conCuenta().borrando)
        while (lenta.responder()) { }
        assertIs<SinCuenta>(app.cuenta.estado(hoy))
        assertTrue(nube.textos.isEmpty())
    }

    @Test
    fun cadaErrorSaleEnSuCampo() {
        fun problema() = app.acceso.estado().problema?.let { it.campo to it.texto }
        assertFalse(app.crear(repetida = "ramon-duerne"))
        assertEquals(CampoDeAcceso.REPETIDA to "Las contraseñas no coinciden. Revisa la segunda.", problema())
        app.crear(correo = "sam")
        assertEquals(CampoDeAcceso.CORREO, problema()?.first)
        app.crear(clave = "corta")
        assertEquals(CampoDeAcceso.CONTRASENA to "Tu contraseña necesita mínimo 8 caracteres.", problema())

        app.crear()
        app.cuenta.cerrarSesion()
        app.crear()
        assertEquals(CampoDeAcceso.CORREO to "Ya hay una cuenta con ese correo. Inicia sesión.", problema())
        app.entrar(clave = "otra-cosa")
        assertEquals(null to "El correo o la contraseña no son correctos.", problema())
        app.acceso.cambiarDeModo()
        assertNull(problema())
    }

    @Test
    fun cerrarLaVentanaDeGoogleNoEsUnError() {
        nube.falla = Falla.CANCELADO
        app.acceso.entrarCon(Acceso.GOOGLE, hoy) { assertFalse(it) }
        assertNull(app.acceso.estado().problema)
        nube.falla = null
        app.acceso.entrarCon(Acceso.GOOGLE, hoy) { assertTrue(it) }
        assertEquals("Sam", app.conCuenta().nombre)
        app.pasos.alEntrarConCuenta()
        assertEquals(Paso.RAMON to "Sam", app.pasos.estado().run { paso to nombre })
        app.pasos.saltar()
        assertEquals("Sam", app.conCuenta().nombre)
    }

    @Test
    fun laContrasenaSeRecuperaPorCorreo() {
        app.acceso.abrir(ModoDeAcceso.ENTRAR)
        app.acceso.recuperarContrasena("") {}
        assertEquals(CampoDeAcceso.CORREO, app.acceso.estado().problema?.campo)
        app.acceso.recuperarContrasena(" $CORREO ") {}
        assertNull(app.acceso.estado().problema)
        assertEquals(
            "Si hay una cuenta con $CORREO, ahí viene el enlace para cambiar tu contraseña.",
            app.acceso.estado().aviso?.texto,
        )
        app.acceso.cerrarAviso()
        assertNull(app.acceso.estado().aviso)
    }

    @Test
    fun sinNombreSeVeElCorreo() {
        app.crear()
        assertEquals(CORREO to "", app.conCuenta().run { nombre to correo })
    }

    @Test
    fun laContrasenaNuncaSeGuardaEnElTelefono() {
        app.crear()
        assertFalse(almacen.valores.values.any { CLAVE in it })
    }

    private fun Dependencias.crearSinEsperar() = acceso.mandar(CORREO, CLAVE, CLAVE, hoy) {}

    private companion object {
        const val CORREO = "sam@correo.com"
        const val CLAVE = "ramon-duerme"
    }
}

/** Responde cuando se le pide, para probar lo que pasa mientras tanto. */
private class NubeLenta(private val nube: Nube) : Nube {
    private val pendientes = ArrayDeque<() -> Unit>()

    fun responder(): Boolean = pendientes.removeFirstOrNull()?.invoke() != null

    override fun leer(cuenta: String, alLeer: (Map<String, String>, Falla?) -> Unit) {
        pendientes += { nube.leer(cuenta, alLeer) }
    }

    override fun guardar(cuenta: String, textos: Map<String, String>, alTerminar: (Falla?) -> Unit) {
        pendientes += { nube.guardar(cuenta, textos, alTerminar) }
    }

    override fun borrar(cuenta: String, alTerminar: (Falla?) -> Unit) {
        pendientes += { nube.borrar(cuenta, alTerminar) }
    }
}
