package com.mevi.pupfocus.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mevi.pupfocus.componentes.BotonDeOrilla
import com.mevi.pupfocus.componentes.BotonPrincipal
import com.mevi.pupfocus.componentes.Campo
import com.mevi.pupfocus.componentes.Enlace
import com.mevi.pupfocus.componentes.Letras
import com.mevi.pupfocus.componentes.Titulo
import com.mevi.pupfocus.dominio.cuenta.Acceso
import com.mevi.pupfocus.presentacion.cuenta.AvisoDeCorreo
import com.mevi.pupfocus.presentacion.cuenta.CampoDeAcceso
import com.mevi.pupfocus.presentacion.cuenta.EstadoAcceso
import com.mevi.pupfocus.presentacion.cuenta.ModoDeAcceso
import com.mevi.pupfocus.presentacion.cuenta.OpcionDeAcceso
import com.mevi.pupfocus.ramon.LocalAtuendo
import com.mevi.pupfocus.ramon.RamonSentado
import com.mevi.pupfocus.presentacion.rincon.Atuendo
import com.mevi.pupfocus.tema.Crema
import com.mevi.pupfocus.tema.PupFocusTema
import com.mevi.pupfocus.tema.Tema
import com.mevi.pupfocus.tema.Tinta

private val ConCorbata = Atuendo(cuello = "corbata", lentes = false, gorro = false)

@Composable
fun PantallaAcceso(
    estado: EstadoAcceso,
    alMandar: (correo: String, contrasena: String, repetida: String) -> Unit,
    alEntrarCon: (Acceso) -> Unit,
    alOlvidar: (correo: String) -> Unit,
    alCambiarDeModo: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Tema.colores.pared)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .background(Tema.colores.hoja)
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Encabezado(estado)
        Column(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Formulario(estado, alMandar, alOlvidar)
            if (estado.accesos.isNotEmpty()) {
                Separador(estado.oCon)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    estado.accesos.forEach { BotonDeAcceso(it, activo = !estado.esperando) { alEntrarCon(it.acceso) } }
                }
            }
            FlowRow(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Letras(estado.preguntaDeCambio, Modifier.padding(start = 8.dp))
                Enlace(estado.botonDeCambio, alCambiarDeModo, activo = !estado.esperando)
            }
        }
    }
}

/** Ramón se para sobre la hoja y se asoma por la orilla, como en el diseño. */
@Composable
private fun Encabezado(estado: EstadoAcceso) = Column(Modifier.background(Tema.colores.pared)) {
    Row(
        Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
        ),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f).align(Alignment.Top).padding(start = 24.dp, top = 20.dp, bottom = 20.dp)) {
            Titulo(estado.titulo)
            Letras(estado.explicacion, Modifier.padding(top = 8.dp), tamano = 17)
        }
        CompositionLocalProvider(LocalAtuendo provides ConCorbata) {
            RamonSentado(Modifier.padding(top = 20.dp).width(124.dp).offset(x = (-2).dp))
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(Tema.colores.hoja, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
    )
}

@Composable
private fun Formulario(
    estado: EstadoAcceso,
    alMandar: (String, String, String) -> Unit,
    alOlvidar: (String) -> Unit,
) {
    var correo by rememberSaveable { mutableStateOf("") }
    // Las contraseñas no se guardan ni para girar la pantalla.
    var contrasena by remember { mutableStateOf("") }
    var repetida by remember(estado.modo) { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    val foco = LocalFocusManager.current
    val (enContrasena, enRepetida) = remember { FocusRequester.createRefs() }
    val creando = estado.modo == ModoDeAcceso.CREAR
    val mandar = {
        foco.clearFocus()
        alMandar(correo, contrasena, repetida)
    }
    val transformacion = if (visible) VisualTransformation.None else PasswordVisualTransformation()
    // Se dice a qué campo ir, porque lo siguiente en la pantalla es "Mostrar".
    val alAcabar = KeyboardActions(onNext = { enRepetida.requestFocus() }, onDone = { mandar() })

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ConEtiqueta("Correo", estado.problemaDe(CampoDeAcceso.CORREO)) { problema ->
            Campo(
                etiqueta = "Correo", valor = correo, alEscribir = { correo = it },
                ayuda = "nombre@correo.com", problema = problema, activo = !estado.esperando,
                tipo = if (creando) ContentType.NewUsername + ContentType.EmailAddress else ContentType.Username + ContentType.EmailAddress,
                teclado = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                alTerminar = KeyboardActions(onNext = { enContrasena.requestFocus() }),
            )
        }
        ConEtiqueta(
            "Contraseña", estado.problemaDe(CampoDeAcceso.CONTRASENA),
            alLado = {
                Enlace(
                    if (visible) "Ocultar" else "Mostrar", { visible = !visible },
                    Modifier.semantics { contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña" },
                    tamano = 15.sp,
                )
            },
        ) { problema ->
            Campo(
                etiqueta = "Contraseña", valor = contrasena, alEscribir = { contrasena = it },
                modifier = Modifier.focusRequester(enContrasena),
                ayuda = estado.ayudaDeContrasena, problema = problema, activo = !estado.esperando,
                tipo = if (creando) ContentType.NewPassword else ContentType.Password,
                transformacion = transformacion,
                teclado = KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = if (creando) ImeAction.Next else ImeAction.Done,
                ),
                alTerminar = alAcabar,
            )
        }
        if (creando) {
            ConEtiqueta("Escríbela otra vez", estado.problemaDe(CampoDeAcceso.REPETIDA)) { problema ->
                Campo(
                    etiqueta = "Escríbela otra vez", valor = repetida, alEscribir = { repetida = it },
                    modifier = Modifier.focusRequester(enRepetida),
                    problema = problema, activo = !estado.esperando, tipo = ContentType.NewPassword,
                    transformacion = transformacion,
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    alTerminar = alAcabar,
                )
            }
        } else {
            Enlace(
                "¿Olvidaste tu contraseña?", { foco.clearFocus(); alOlvidar(correo) },
                Modifier.align(Alignment.End), activo = !estado.esperando, tamano = 15.sp,
            )
        }
        estado.aviso?.let { Aviso(it) }
        estado.problema?.takeIf { it.campo == null }?.let { Problema(it.texto) }
        if (estado.esperando) {
            Box(Modifier.fillMaxWidth().height(54.dp), Alignment.Center) {
                CircularProgressIndicator(
                    Modifier.semantics { contentDescription = "Un momento" }, color = Tema.colores.texto,
                )
            }
        } else {
            BotonPrincipal(
                estado.boton, { mandar() }, Modifier.padding(top = if (creando) 10.dp else 0.dp),
                fondo = Tema.colores.accion, letra = Color.White,
            )
        }
    }
}

private fun EstadoAcceso.problemaDe(campo: CampoDeAcceso): String? = problema?.takeIf { it.campo == campo }?.texto

/** El nombre del campo arriba y, si hay, su problema abajo. */
@Composable
private fun ConEtiqueta(
    etiqueta: String,
    problema: String?,
    alLado: @Composable () -> Unit = {},
    campo: @Composable (problema: String?) -> Unit,
) = Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // El campo ya lo dice.
        Letras(etiqueta, Modifier.weight(1f).padding(bottom = 4.dp).clearAndSetSemantics {}, peso = FontWeight.ExtraBold)
        alLado()
    }
    campo(problema)
    problema?.let { Problema(it, Modifier.padding(top = 4.dp)) }
}

@Composable
private fun Problema(texto: String, modifier: Modifier = Modifier) = Letras(
    texto, modifier.semantics { liveRegion = LiveRegionMode.Polite },
    peso = FontWeight.ExtraBold, color = Tema.colores.alerta,
)

@Composable
private fun Aviso(aviso: AvisoDeCorreo) = Column(
    Modifier
        .fillMaxWidth()
        .background(Tema.colores.verde, RoundedCornerShape(16.dp))
        .padding(14.dp)
        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
) {
    Letras(aviso.titulo, peso = FontWeight.ExtraBold, color = Crema, tamano = 17)
    Letras(aviso.texto, color = Crema)
}

@Composable
private fun Separador(texto: String) = Row(
    Modifier.padding(vertical = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    HorizontalDivider(Modifier.weight(1f), color = Tema.colores.raya)
    Letras(texto)
    HorizontalDivider(Modifier.weight(1f), color = Tema.colores.raya)
}

/** Blanco de día y de noche. */
@Composable
private fun BotonDeAcceso(opcion: OpcionDeAcceso, activo: Boolean, alTocar: () -> Unit) =
    BotonDeOrilla(opcion.nombre, alTocar, color = Tinta, fondo = Color.White, activo = activo)

@Preview
@Composable
private fun DeDia() = Muestra(deNoche = false)

@Preview
@Composable
private fun DeNoche() = Muestra(deNoche = true)

@Composable
private fun Muestra(deNoche: Boolean) = PupFocusTema(deNoche) {
    PantallaAcceso(
        EstadoAcceso(
            modo = ModoDeAcceso.ENTRAR, titulo = "¡Qué bueno verte!", explicacion = "Ramón te guardó el lugar.",
            boton = "Iniciar sesión", oCon = "o entra con",
            accesos = listOf(OpcionDeAcceso(Acceso.GOOGLE, "Continuar con Google")),
            preguntaDeCambio = "¿No tienes cuenta?", botonDeCambio = "Crear cuenta", ayudaDeContrasena = "",
            esperando = false, problema = null, aviso = null,
        ),
        { _, _, _ -> }, {}, {}, {},
    )
}
