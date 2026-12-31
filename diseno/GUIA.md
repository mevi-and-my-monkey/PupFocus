# Guía para programar PupFocus en KMP

2026-12-29 · Alejandro

## Qué se comparte y qué no

Las reglas y los datos se escriben una sola vez en `sharedLogic`. Las pantallas son nativas: Compose en Android (`sharedUI`) y SwiftUI en iPhone (`iosApp`).

| Parte | Android | iPhone |
| --- | --- | --- |
| Pantallas y animaciones | `sharedUI`, en Compose | `iosApp`, en SwiftUI |
| Plan del ciclo, premios y racha | `sharedLogic` | `sharedLogic` |
| Datos guardados en el teléfono | `sharedLogic` | `sharedLogic` |
| Programar y cancelar avisos | AlarmManager | UNUserNotificationCenter |
| Tiempo en la pantalla de bloqueo | Notificación con contador | Live Activity |
| Entrar con Google | Sí | Sí |
| Entrar con Apple | Después | Después |
| Imágenes y letras | `composeResources` | Catálogo de Xcode y carpeta `Fonts` |
| Colores | `Colores.kt` | Catálogo de Xcode, con día y noche |

Referencias de diseño: [Propuesta E, todas las pantallas](https://claude.ai/artifact/GxJa2xWaEy7roqD1yoidaj#page-Propuesta-E-Cuento) y [prototipo que se puede recorrer](https://claude.ai/artifact/GxJa2xWaEy7roqD1yoidaj#page-Prototipo-PupFocus).

## Cómo se ve en iPhone

En iPhone se conservan Ramón, sus lugares, los colores, los textos y los flujos; los controles son los de Apple. La Propuesta E muestra el contenido de cada pantalla, no la forma exacta de los controles.

| Parte | Control en iPhone |
| --- | --- |
| Menú de abajo | `TabView` con cuatro pestañas |
| Rincón, Progreso y Ajustes | `NavigationStack` con título grande |
| Ajustes y Tu cuenta | `Form` con `Toggle` y `Stepper` |
| Terminar antes, permiso y “Al volver” | `.sheet` a media altura |
| Borrar la cuenta | `confirmationDialog` |
| Botones | Los del sistema, con el color `accion` |
| Íconos | SF Symbols |
| Letra | San Francisco; Young Serif solo en el temporizador y los títulos ilustrados |

También debe respetar el tamaño de letra del teléfono, VoiceOver y “reducir movimiento”.

## Reglas del tiempo

El tiempo nunca se cuenta segundo a segundo: se guarda **a qué hora termina cada tramo** y lo que falta se calcula con el reloj. Así es correcto aunque la app se cierre o el teléfono se bloquee.

Al tocar “Empezar” se calcula el ciclo completo de una vez. Con los valores de fábrica son 4 sesiones de 25 minutos, 3 descansos de 5 y un descanso largo de 15: 130 minutos.

```kotlin
enum class Fase { FOCO, CORTO, LARGO }

data class Tramo(val fase: Fase, val sesion: Int, val inicio: Long, val fin: Long) // milisegundos

fun planCiclo(inicio: Long, foco: Int, corto: Int, largo: Int, ciclo: Int): List<Tramo> {
    val plan = mutableListOf<Tramo>()
    var t = inicio
    for (n in 1..ciclo) {
        plan += Tramo(Fase.FOCO, n, t, t + foco * 60_000L)
        t += foco * 60_000L
        val (fase, min) = if (n < ciclo) Fase.CORTO to corto else Fase.LARGO to largo
        plan += Tramo(fase, n, t, t + min * 60_000L)
        t += min * 60_000L
    }
    return plan
}

fun tramoActual(plan: List<Tramo>, ahora: Long): Tramo? =
    plan.firstOrNull { ahora >= it.inicio && ahora < it.fin }
```

| Situación | Qué pasa |
| --- | --- |
| Termina una sesión | El descanso empieza solo |
| Termina un descanso corto | La siguiente sesión empieza sola |
| “Empezar automáticamente” apagado | Al acabar el descanso espera a que toque “Empezar” |
| Termina el descanso largo | Siempre espera; nunca empieza otro ciclo solo |
| Pausa | Se guarda lo que falta y se cancelan los avisos; al continuar se recalcula el plan |
| “5 minutos más” | Vuelve al descanso 5 minutos y recorre el resto del plan |
| “Hoy ya no” o “Terminar la sesión” | Se cancela el plan; la sesión incompleta no cuenta |
| “Seguir concentrado” o “Saltar descanso” | La siguiente sesión empieza en ese momento |
| Cambia los minutos en Ajustes | Aplica desde la siguiente vez que toque “Empezar” |

Bajo el reloj de Concentración se lee en qué sesión va: “Sesión 2 de 4”. En pausa es una etiqueta llena: “Sesión 2 de 4, en pausa”. Con “Pausar 5 minutos” se agrega “Sigue sola en 04:32”. No está en las imágenes: se añadió porque la pausa no se notaba.

En Sesión completa el descanso ya está corriendo. Por eso, bajo el título se lee “Terminaste la sesión 2 de 4” y “Tu descanso ya empezó: 04:48”. En la última cambia a “Terminaste las 4 sesiones” y “Tu descanso largo ya empezó: 14:48”. En el descanso corto se lee “Sigue la sesión 3 de 4”. Tampoco está en las imágenes: se añadió porque no se sabía si seguía un descanso o si ya había terminado todo.

### Al volver a la app

Si terminaron dos o más sesiones sin abrir la app ni tocar un aviso, Ramón pregunta “¿Estuviste concentrado?”. Las que la persona desmarca no cuentan para horas ni premios. La racha no se quita.

Si fue una sola, cuenta sin preguntar.

## Avisos y sonidos

Todos los avisos del ciclo se programan **juntos, al tocar “Empezar”**. Así llegan aunque el teléfono cierre la app. Con 4 sesiones son 11; con 8, el máximo, son 23.

| Momento | Título | Texto | Sonido |
| --- | --- | --- | --- |
| Empieza el descanso | ¡Lo lograste! | Ramón ya se echó a descansar. Tienes 5 minutos. | Un ladrido suave |
| Falta 1 minuto para volver | Empezamos en 1 minuto | Ramón ya se está despertando. | Bostezo bajito |
| Empieza la sesión | ¡A concentrarse! | Ya empezó tu sesión 2 de 4. | Dos ladridos cortos |
| Termina el descanso largo | Ramón ya despertó | ¿Empezamos otra? | Dos ladridos cortos |

El aviso “¡A concentrarse!” lleva dos botones: **5 minutos más** y **Hoy ya no**. Con “Ladridos suaves” apagado, los avisos llegan sin ladrido.

### Android

- **Permiso:** desde Android 13 hay que pedir `POST_NOTIFICATIONS`. Se pide después de la pantalla de Ramón, no al abrir la app.
- **Hora exacta:** usar `setExactAndAllowWhileIdle()`, que funciona con el ahorro de batería. PupFocus es un temporizador, así que puede declarar `USE_EXACT_ALARM`; Google Play [revisa ese permiso](https://support.google.com/googleplay/android-developer/answer/16810878). En Android 12 se usa `SCHEDULE_EXACT_ALARM`.
- **Al reiniciar el teléfono** se borran las alarmas. Hay que reprogramarlas al recibir `BOOT_COMPLETED` ([documentación](https://developer.android.com/develop/background-work/services/alarms)).
- **Un canal por sonido:** el sonido de un canal [no se puede cambiar después de crearlo](https://developer.android.com/develop/ui/views/notifications/channels). Crear cuatro: descanso, un minuto, sesión y sin sonido.
- **Pantalla de bloqueo:** una notificación fija con cuenta regresiva (`setUsesChronometer` y `setChronometerCountDown`), que cada alarma actualiza al cambiar de tramo.

### iPhone

- **Avisos locales** con `UNUserNotificationCenter`, uno por cada momento del plan.
- **Sonidos:** archivos de [menos de 30 segundos](https://developer.apple.com/documentation/usernotifications/unnotificationsound) en formato aiff, wav o caf.
- **Pantalla de bloqueo:** una Live Activity, que se escribe en SwiftUI dentro de una extensión de widgets. Se inicia con la app abierta y dura [hasta 8 horas](https://developer.apple.com/documentation/activitykit/displaying-live-data-with-live-activities).

> ⚠️ En iPhone, la app no puede asegurar el cambio de “Sesión 1” a “Descanso” en la Live Activity en el momento exacto si está cerrada. Hacerlo puntual requiere un servidor que mande el cambio. Sin servidor, conviene mostrar la hora en que termina el tramo y actualizarla cuando se abra la app. Los avisos con sonido sí llegan a tiempo.

## Pantallas y navegación

El menú de abajo tiene cuatro lugares: **Inicio, Rincón, Progreso y Ajustes**. Si hay una sesión o un descanso en curso, Inicio abre ese momento y no la pantalla para empezar.

| Pantalla | Se llega desde | Lleva a |
| --- | --- | --- |
| Bienvenida | Primera vez que se abre | Crear cuenta, Iniciar sesión, Pasos |
| Pasos 1 a 3 | Bienvenida o cuenta nueva | Antes de empezar |
| Antes de empezar | Inicio, sin sesión en curso | Permiso para avisos la primera vez; después, Concentración |
| Permiso para avisos | Primer “Empezar” | Concentración, con permiso o sin él |
| Concentración | Empezar, o fin de un descanso | Terminar antes, Sesión completa |
| Terminar antes | Botón de saltar en Concentración | Seguir, pausar o volver a empezar |
| Sesión completa | Fin de una sesión con la app abierta | Descanso o siguiente sesión |
| Descanso corto y largo | Fin de una sesión | Siguiente sesión, o Antes de empezar después del largo |
| Al volver | Dos o más sesiones sin abrir la app | El momento actual del ciclo |
| Rincón | Menú | Cambiar de lugar, Su ropa |
| Su ropa | “Vestirlo” en la sala | Rincón |
| Progreso | Menú | Historial |
| Progreso del primer día | Menú, sin ninguna sesión | Antes de empezar |
| Historial | Progreso | Progreso |
| Ajustes | Menú | Crear cuenta o Tu cuenta |
| Tu cuenta | Ajustes | Cerrar sesión, Borrar la cuenta |

Si un aviso llega con la app abierta en Rincón, Progreso o Ajustes, aparece como un mensaje arriba durante 6 segundos. La pantalla no cambia sola.

## Premios

Los objetos de la casa se ganan con **sesiones contadas en total**; la ropa, con **días de racha**. Nada de lo ganado se pierde al romper la racha.

| Lugar | Sesión en la que llega cada objeto |
| --- | --- |
| Sala | Tapete 1, lámpara 3, planta 5, cuadro 7, cojín 9, librero 11 |
| Recámara | Cama gris 14, cobija 17, pato 20, gato 23, luna 26, canasta 29 |
| Cocina | Plato 33, croquetas 37, reloj 41, mesita 45, repisa 49, refri 53 |
| Patio | Pelota 57, hueso 61, macetas 65, luces 69, casita 73, alberca 77 |

Un lugar se abre al completar el anterior: la recámara en la sesión 11, la cocina en la 29 y el patio en la 53. Parque y playa quedan para una actualización, con un objeto cada 6 sesiones.

| Ropa | Se gana con |
| --- | --- |
| Paliacate | Desde el inicio |
| Gorro | Racha de 3 días |
| Corbata | Racha de 5 días |
| Lentes | Racha de 10 días |
| Capa | Racha de 20 días |

Paliacate, corbata y capa van en el cuello, así que ponerse uno quita los otros. El gorro y los lentes se combinan con cualquiera.

| Retrato | Se gana con |
| --- | --- |
| Paliacate | Desde el inicio |
| Riendo | Primera sesión |
| Dormido | Primer ciclo completo |
| Gorro, corbata y lentes | La misma racha que su prenda |

En Progreso, cada hueco dice su meta, por ejemplo “Racha de 10 días”. En las imágenes dice “Falta uno”; se cambió para que se sepa cómo ganarlo.

La **racha** sube 1 con la primera sesión completa de cada día, según la fecha del teléfono al terminar. Un día sin sesiones la regresa a 0.

## Diseño

Cada color tiene su par de día y de noche; están listos en `Colores.kt` para Android y en el catálogo de Xcode para iPhone.

| Uso | Nombre | Día | Noche |
| --- | --- | --- | --- |
| Fondo | pared | #F4C9A3 | #1D2742 |
| Texto | texto | #2B1D18 | #FFF0DA |
| Texto secundario | tenue | #6B4630 | #B9BDD3 |
| Sillón y paneles | verde | #1F4D45 | #17403A |
| Hojas que suben | hoja | #FFF4E2 | #2A3557 |
| Botón principal | accion | #1F4D45 | #2F7566 |
| Líneas | raya | #D9A67B | #3D4869 |
| Error | alerta | #8A3A1E | #FFB59A |
| Correcto | bien | #1F6A52 | #8FD8C0 |

### Letras

Dos familias gratuitas de Google Fonts: [Young Serif](https://fonts.google.com/specimen/Young+Serif) para títulos y números grandes, y [Figtree](https://fonts.google.com/specimen/Figtree) para todo lo demás.

| Texto | Letra | Tamaño |
| --- | --- | --- |
| Temporizador | Young Serif | 88 sp |
| Título de pantalla | Young Serif | 30 a 47 sp |
| Botones | Figtree 800 | 17 sp |
| Texto | Figtree 400 a 600 | 16 a 18 sp |
| Detalles | Figtree 600 | 14 sp |

### Medidas

El diseño está hecho a 320 × 700 dp. En pantallas más grandes crece el espacio alrededor de Ramón; los botones y textos conservan su tamaño.

- Botones de 50 a 54 dp de alto, con esquinas de 16 dp. Todo lo que se toca mide al menos 44 dp; en Android conviene 48.
- Paneles y hojas con esquinas de 26 dp y margen de 24 dp a los lados.
- El rincón es una escena de 320 × 336 dp. Cada objeto es una imagen de ese mismo tamaño: se apilan sin calcular posiciones.

### Movimiento de Ramón

| Gesto | Dónde | Movimiento | Duración |
| --- | --- | --- | --- |
| Respira | Concentración | Crece 1.8 % de alto, desde los pies | 3.8 s, continuo |
| Mueve la cola | Concentración | Gira de 4° a −13°, desde 69 % de ancho y 76.6 % de alto | 1.9 s de ida |
| Parpadea | Concentración | Aparece la capa de párpados | Cada 4.6 s |
| Saluda | Bienvenida | Se ladea de −6° a 5° | 4.5 s |
| Duerme | Descanso y rincón | Crece 3 % de alto | 4.8 s |
| Celebra | Sesión completa | Dos brincos de 22 dp; la cola, cada 0.16 s | 3 s |

Si el teléfono tiene activado “reducir movimiento”, Ramón se queda quieto.

### Poses y fondos al concentrarse

En cada sesión cambia lo que hace Ramón y lo que pasa detrás. La regla vive en `Turno.kt`, en `sharedLogic`.

- Sesiones 1, 3, 5…: acompaña la actividad. Leer alterna `LEE` y `LEE_ECHADO`; Trabajar es `TRABAJA` y Estudiar, `ESTUDIA`.
- Sesiones 2, 4, 6…: una sorpresa, en este orden y sin repetir hasta que salen todas: `DE_PASEO`, `MUSICA`, `SE_ASOMA`, `MARIPOSA`, `MIRA_EL_CIELO`, `JUEGA`, `PANZA_ARRIBA`, `CURIOSO`.
- Fondo de día: nubes, hojas, pajaritos, lluvia. De noche: estrellas fugaces, luciérnagas, nubes, hojas, lluvia.
- No cambia a media sesión, ni al pausar, reiniciar o cerrar la app. Al empezar otra, sí.
- Con el gorro puesto no salen las poses con audífonos (`MUSICA` y `PANZA_ARRIBA`).
- En pausa todo se detiene donde va y después sigue desde ahí. Con “reducir movimiento” se ve la escena completa, pero quieta.
- Detrás de los textos, las hojas y la lluvia casi se borran, para que siempre se lean.
- Se mueve a unos 30 cuadros por segundo, para cuidar la batería.

## Datos y cuenta

El teléfono es la fuente principal y la app funciona completa sin cuenta ni internet. La cuenta solo guarda una copia.

| Dato | Qué se guarda |
| --- | --- |
| Sesión hecha | Identificador único, actividad, inicio, fin, minutos y si cuenta |
| Ciclo en curso | El plan completo y, si está en pausa, la hora de la pausa |
| Pose y fondo de la sesión | Lo que tocó en esta sesión y la última pose de cada tipo, para no repetirla |
| Racha | Días y último día con sesión |
| Rincón y ropa | Qué objetos están puestos; lo ganado se calcula con las sesiones y la racha |
| Ajustes | Minutos, sesiones por ciclo, inicio automático, ladridos, avisos y modo noche |
| Perfil | Nombre y, si hay cuenta, el correo |

Al crear la cuenta se sube lo que ya había en el teléfono. Al entrar en otro teléfono se juntan las sesiones por su identificador, sin borrar las de ninguno.

- Las cuentas y la copia van en Firebase. El ciclo en curso, la pose de la sesión y el permiso de avisos no se copian: son de cada teléfono.
- Lo que la persona elige (nombre, rincón, ropa y ajustes) se queda como en la cuenta, salvo lo que cambió en ese teléfono después de la última copia.
- Las sesiones que esperan respuesta en “Al volver” se copian cuando ya la tienen.
- Cerrar sesión deja todo en el teléfono; solo se detiene la copia.

### Firebase

- La copia vive en Firestore, en `cuentas/{id}/partes/{clave}`: una parte `general` y una por cada mes de sesiones. Cada parte es un solo campo, `texto`.
- Cada persona solo ve lo suyo. Las reglas están en `firestore.rules`; al cambiarlas hay que pegarlas y publicarlas en Firebase.
- Android usa `CuentasDeFirebase.kt` y `NubeDeFirestore.kt`, en `androidApp`; iPhone, los mismos nombres en Swift. Las reglas de la copia siguen solo en `sharedLogic`.
- Por seguridad, Firebase solo deja borrar la cuenta a quien entró hace poco. Si no, o si su sesión ya no vale, no se borra nada y la app pide entrar otra vez. Eso se revisa antes de empezar a borrar.
- `androidApp/google-services.json` y `iosApp/iosApp/GoogleService-Info.plist` se descargan de Firebase y no se suben a GitHub. Sin ellos, Android no compila y iPhone no abre.
- Al publicar en Play Store hay que agregar a Firebase la huella SHA-1 de la tienda, o “Continuar con Google” no funcionará ahí. Los pasos, junto con lo de ProGuard, están en `PUBLICAR.md`.
- En iPhone, si cambia el nombre de la app al tener Apple Developer, hay que registrarla otra vez en Firebase y actualizar `ENLACE_DE_GOOGLE`, en `Config.xcconfig`.

### Accesos

| Acceso | iPhone | Android |
| --- | --- | --- |
| Sin cuenta | Sí | Sí |
| Correo y contraseña | Sí | Sí |
| Google | Sí | Sí |
| Apple | Después | Después |

- La contraseña se escribe dos veces al crear la cuenta y lleva mínimo 8 caracteres. Nunca se guarda en el teléfono: la recibe el servicio de cuentas.
- “¿Olvidaste tu contraseña?” manda un correo de Firebase con un enlace para cambiarla.
- “Continuar con Apple” está oculto en las dos apps hasta tener la cuenta de desarrollador de Apple. Se prende en `ACCESOS`, en `Cuenta.kt`. Primero se publica en Play Store.
- Si la app ofrece Google en iPhone, Apple pide otra opción que cuide la privacidad, como Entrar con Apple ([regla 4.8](https://developer.apple.com/app-store/review/guidelines/)).
- La cuenta debe poder [borrarse desde la app](https://developer.apple.com/help/app-review/guideline-reference/5-1-1-account-deletion/). El borrado es completo: cuenta, copia y datos del teléfono.

## Orden para construirla

La cuenta va al final: la app ya sirve sin ella, y así se puede probar antes con gente.

1. Tema, letras e imágenes, con la pantalla de Concentración en día y noche.
2. Plan del ciclo guardado en el teléfono. Prueba: empezar, cerrar la app, volver y ver el tiempo correcto.
3. Avisos y sonidos en los dos teléfonos, con la pantalla bloqueada.
4. Sesión completa, descansos, terminar antes y “Al volver”.
5. Rincón, ropa, progreso e historial.
6. Primeros pasos y ajustes.
7. Tiempo en la pantalla de bloqueo.
8. Cuenta, copia y borrado.

## Por decidir

- [x] ¿Qué servicio guardará las cuentas y la copia? Firebase.
- [x] ¿Cómo se recupera una contraseña olvidada? Con el correo de Firebase.
- [x] ¿Cómo entra en Android quien creó su cuenta con Apple? También con Apple, cuando se prenda.
- [ ] ¿Se graban los ladridos y el bostezo de Ramón?
- [x] ¿Cómo se ganan “Sus retratos” en Progreso? Con la primera sesión, el primer ciclo completo y la racha. Ver “Premios”.

## Armar a Ramón

Todas las imágenes `ramon_*` sentadas y `ramon_ropa_*` miden lo mismo: se apilan sin mover nada.

- Con movimiento: `cola_sentado`, `cuerpo_sentado`, `parpados`.
- Con ropa: `cola_sentado`, `ropa_torso`, luego `ropa_paliacate`, `ropa_corbata` o `ropa_capa`, `ropa_cabeza`, `parpados`, `ropa_lentes`, `ropa_gorro`.
- Celebrando: `cola_celebra`, `cuerpo_celebra`.

## Armar los lugares

Escena de 320 x 336 dp. `lugar_*` y `objeto_*` tienen ese tamaño. Orden, de atrás hacia adelante:

| Lugar | Orden | Ramón (izquierda, arriba, ancho en dp) |
| --- | --- | --- |
| Sala | librero, tapete, cuadro, planta, lampara, cojin | `duerme` 62, 162, 196 |
| Recámara | luna, canasta, camagris, pato, gato, Ramón, cobija | `duerme` 62, 158, 196 |
| Cocina | refri, reloj, repisa, mesita, croquetas, plato | `sentado` 72, 20, 170 |
| Patio | luces, casita, macetas, alberca, pelota, hueso | `celebra` 66, 20, 170 |

`duerme`, `celebra` y `saluda` son imágenes fijas: la ropa por capas existe sentado y en las poses al concentrarse.

De noche, Ramón se muestra con 90 % de brillo.

## Animaciones exactas

`animaciones.html` las muestra en movimiento (se abre en el navegador, dentro del proyecto). Todas usan aceleración suave de entrada y salida, y el punto fijo es el centro de abajo, salvo la cola. Los porcentajes son del tiempo del ciclo.

| Animación | Capas | Valores |
| --- | --- | --- |
| Respira, 3.8 s | Todas | Escala 1 → 1.008 × 1.018 a la mitad → 1 |
| Cola, 1.9 s de ida y vuelta alternada | `cola_sentado` | De 4° a −13°, punto fijo 69 %, 76.6 % |
| Cola feliz, 0.16 s alternada | `cola_celebra` | Igual que la anterior |
| Parpadeo, 4.6 s | `parpados` | Opacidad 0; sube a 1 del 93 al 94.2 %, se queda hasta 96.4 % y vuelve a 0 en 97.5 % |
| Saluda, 4.5 s | `saluda` | 0° hasta 20 %; −6° de 32 a 46 %; 5° de 58 a 70 %; 0° desde 80 % |
| Duerme, 4.8 s | `duerme` | Escala 1 → 1.012 × 1.03 a la mitad → 1 |
| Celebra, 3 s | Todas | 5 y 25 %: escala 1.04 × 0.95; 13 y 33 %: sube 22 y escala 0.98 × 1.03; 20 y 40 %: baja y escala 1.03 × 0.97; desde 44 %: quieto |

## Poses al concentrarse

Son capas que se acomodan sobre un lienzo de 320 x 640 dp; los botones empiezan a los 528. Las medidas y los movimientos de cada capa están en `Poses.kt` (Android) y `Poses.swift` (iPhone), con los mismos números: si cambia uno, cambia el otro. Los fondos se dibujan en `Fondos.kt` y `Fondos.swift`, sin imágenes.

- La cabeza es siempre `ropa_cabeza` con sus párpados y su ropa, y gira desde el cuello (46 %, 62 %). La prenda del cuello no gira.
- La cola es siempre `cola_sentado`, a otro tamaño y ángulo.
- De espaldas, cada prenda tiene su imagen: `pose_espaldas_paliacate`, `_corbata`, `_capa` y `_gorro`. Los lentes no se ven.

## Imágenes, letras y colores

Los nombres son iguales en Android (`Res.drawable.ramon_sentado`) y iPhone (`Image(.ramonSentado)`).

| Grupo | Uso |
| --- | --- |
| `ramon_*` | Ramón y sus capas |
| `pose_*` | El cuerpo de Ramón en las poses al concentrarse |
| `con_*` | Lo que usa al concentrarse: libro, computadora, taza, notas, pelota y mariposa |
| `lugar_*_dia`, `lugar_*_noche` | Fondo de cada lugar |
| `objeto_*` | Objeto dentro de la escena |
| `mini_*` | Miniatura del objeto o la ropa en los botones |
| `retrato_*` | Los seis retratos de Progreso |
| `ic_*` (solo Android) | Íconos de los botones |

Nombres de las letras en iPhone: `YoungSerif-Regular`, `Figtree-Regular`, `Figtree-Medium`, `Figtree-SemiBold`, `Figtree-Bold`, `Figtree-ExtraBold`. Faltan registrar en `Info.plist` (`UIAppFonts`).

| Android | SF Symbol en iPhone |
| --- | --- |
| `ic_inicio` | `house.fill` |
| `ic_rincon` | `lamp.table.fill` |
| `ic_progreso` | `chart.bar.fill` |
| `ic_ajustes` | `gearshape.fill` |
| `ic_continuar` | `play.fill` |
| `ic_pausar` | `pause.fill` |
| `ic_reiniciar` | `arrow.counterclockwise` |
| `ic_saltar` | `forward.end.fill` |
| `ic_atras` | `chevron.left` |
| `ic_adelante` | `chevron.right` |
| `ic_menos` | `minus` |
| `ic_mas` | `plus` |
| `ic_palomita` | `checkmark` |
| `ic_candado` | `lock.fill` |
| `ic_huella` | `pawprint.fill` |
| `ic_ver` | `eye` |
| `ic_cerrar` | `xmark` |
| `ic_sin_internet` | `wifi.slash` |

## Lo que todavía no existe

- Sonidos: tres archivos (descanso, un minuto, sesión). Mientras tanto, usar el sonido del sistema.
- Logos de Google y Apple: usar los botones oficiales de cada plataforma.
- Íconos de iPhone para el modo oscuro y el modo teñido: por ahora solo hay uno.
