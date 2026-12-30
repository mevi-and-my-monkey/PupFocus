Vamos a construir PupFocus, una app de pomodoro con mi perro Ramón, para Android y iPhone. El proyecto ya está creado con Kotlin Multiplatform y tiene las imágenes, las letras y los colores. De código solo tiene la plantilla.

Háblame en español y con palabras sencillas.

## Lee esto primero

1. `diseno/GUIA.md`: reglas del tiempo, avisos, premios, pantallas, colores, animaciones y nombres de las imágenes. Es la fuente principal.
2. `diseno/pantallas/`: cada pantalla de día y de noche. Abre la imagen de una pantalla antes de programarla y usa sus textos tal cual.
3. `diseno/animaciones.html`: cómo se mueve Ramón. Lee el CSS para los valores.
4. `diseno/kotlin/`: reglas ya escritas (`PlanCiclo`, `Premios`), sus pruebas y los colores de Android.

## Cómo se divide

- `sharedLogic`: reglas, datos guardados y estado. Nada de interfaz.
- `sharedUI` y `androidApp`: pantallas de Android en Compose.
- `iosApp`: pantallas de iPhone en SwiftUI. No las hagas con Compose.

En iPhone debe sentirse como una app típica de Apple: usa los controles, la navegación, las hojas y los SF Symbols del sistema, como indica la sección "Cómo se ve en iPhone". Conserva a Ramón, sus lugares, los colores, los textos y los flujos. Las imágenes de `diseno/pantallas` mandan en Android; en iPhone sirven para el contenido, no para copiar la forma de los controles.

## Reglas

- El tiempo sale de la hora en que termina cada tramo, nunca de un contador que resta segundos.
- Las reglas viven una sola vez en `sharedLogic`; Swift no las repite.
- Usa las imágenes que ya existen. Si falta una, dime cuál; no la inventes ni uses emojis en su lugar.
- Respeta día y noche, el tamaño de letra del teléfono, los lectores de pantalla y "reducir movimiento".
- Antes de agregar una librería, revisa que funcione con la versión de Kotlin del proyecto y dime para qué es.
- No decidas por tu cuenta lo que está en "Por decidir": pregúntame cuando llegue el momento.
- No subas nada a internet ni hagas push sin que te lo pida.

## Fases

Al terminar cada una, compila Android y iPhone, corre las pruebas, haz un commit, dime cómo probarla y espera mi visto bueno para seguir.

0. **Preparación.** Trabaja en una rama nueva. Guarda en un commit las imágenes y archivos de diseño que están sin guardar. Agrega `.DS_Store`, `.kotlin/` y `xcuserdata/` a `.gitignore`. Pasa las reglas y pruebas de `diseno/kotlin` a `sharedLogic` y `Colores.kt` a `sharedUI`. Registra las letras en `Info.plist`. Crea un `CLAUDE.md` corto con estas reglas. Confirma que las dos apps abren.
1. **Concentración.** Esa pantalla en los dos teléfonos, de día y de noche, con Ramón respirando, moviendo la cola y parpadeando.
2. **Tiempo.** Antes de empezar, ciclo completo guardado en el teléfono y pausa. Prueba: empezar, cerrar la app, volver y ver el tiempo correcto.
3. **Avisos.** Permiso y avisos programados en los dos teléfonos, con la pantalla bloqueada. Usa el sonido del sistema hasta que te dé los ladridos.
4. **Momentos.** Sesión completa, descansos, terminar antes y "Al volver".
5. **Rincón y progreso.** Los cuatro lugares, la ropa, el progreso y el historial.
6. **Primeros pasos y ajustes.** Bienvenida, pasos y ajustes. Deja fuera los botones de cuenta por ahora.
7. **Pantalla de bloqueo.** Notificación con contador en Android y Live Activity en iPhone.
8. **Cuenta.** Al final. Antes de empezarla, pregúntame lo pendiente de "Por decidir".

Empieza leyendo los archivos de `diseno`. Después dime en pocas líneas qué entendiste, qué dudas tienes y qué vas a hacer en la fase 0, y espera mi respuesta antes de cambiar algo.
