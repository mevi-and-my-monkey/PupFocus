# PupFocus

App de pomodoro con el perro Ramón, para Android y iPhone, en Kotlin Multiplatform. Habla en español y con palabras sencillas.

La fuente principal es `diseno/GUIA.md`; las fases y el encargo están en `diseno/PROMPT.md`. Abre la imagen de `diseno/pantallas` antes de programar una pantalla y usa sus textos tal cual.

## Dónde va cada cosa

- `sharedLogic`: reglas, datos guardados y estado. Nada de interfaz.
- `sharedUI` y `androidApp`: pantallas de Android en Compose.
- `iosApp`: pantallas de iPhone en SwiftUI, con controles, navegación y SF Symbols de Apple. Nunca en Compose.

## Arquitectura: SOLID y Clean Architecture

Paquetes de `sharedLogic`, bajo `com.mevi.pupfocus`. Se crean cuando hacen falta, sin capas vacías:

- `dominio`: modelos, reglas puras e interfaces. No depende de otra capa ni de la plataforma.
- `casosdeuso`: acciones como empezar o pausar. Solo depende de `dominio`.
- `datos`: implementa las interfaces de `dominio`.
- `presentacion`: estado de cada pantalla, a partir de los casos de uso.

Compose y SwiftUI solo dibujan el estado y mandan acciones. Las dependencias entran por el constructor. La hora siempre se recibe como dato (`ahora`), para poder probar.

## Reglas

- El tiempo sale de la hora en que termina cada tramo, nunca de un contador que resta segundos.
- Las reglas viven una sola vez en `sharedLogic`; Swift no las repite.
- Usa las imágenes que ya existen. Si falta una, dilo; no la inventes ni uses emojis.
- Respeta día y noche, tamaño de letra, lectores de pantalla y "reducir movimiento".
- Antes de agregar una librería, revisa que funcione con la versión de Kotlin del proyecto y explica para qué es.
- Pregunta lo que está en "Por decidir" de la guía; no lo decidas.
- No hagas push ni subas nada a internet sin que se pida.
- Al terminar una fase: compila las dos apps, corre las pruebas, haz un commit, explica cómo probarla y espera el visto bueno.

## Comandos

```bash
./gradlew :sharedLogic:testAndroidHostTest :sharedLogic:iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build
```
