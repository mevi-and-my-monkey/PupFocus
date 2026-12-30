<div align="center">

<img src="diseno/capturas/icono.png" width="120" alt="Ícono de PupFocus">

# PupFocus

**Concéntrate con Ramón a tu lado.**

Un pomodoro para Android y iPhone con un perro que te acompaña mientras estudias, trabajas o lees.

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.11.1-4285F4?logo=jetpackcompose&logoColor=white)
![SwiftUI](https://img.shields.io/badge/SwiftUI-iOS_18.2+-0A84FF?logo=swift&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0+-3DDC84?logo=android&logoColor=white)
![Estado](https://img.shields.io/badge/estado-en_desarrollo-E8731F)

<br>

<img src="diseno/capturas/android_foco.png" width="24%" alt="Concentración: quedan 17:43 de la sesión 1 de 4 y Ramón lee un libro"> <img src="diseno/capturas/android_completa.png" width="24%" alt="Sesión completa: Ramón celebra y el descanso ya empezó"> <img src="diseno/capturas/android_descanso.png" width="24%" alt="Descanso corto: Ramón duerme"> <img src="diseno/capturas/android_rincon.png" width="24%" alt="El rincón de Ramón con los objetos ganados">

</div>

## Contenido

- [Qué hace](#qué-hace)
- [Capturas](#capturas)
- [Cómo está hecha](#cómo-está-hecha)
- [Cómo correrla](#cómo-correrla)
- [Firebase](#firebase)
- [Pruebas](#pruebas)
- [Estado del proyecto](#estado-del-proyecto)
- [Privacidad](#privacidad)

## Qué hace

- **Sesiones y descansos que siguen solos.** De fábrica son 4 sesiones de 25 minutos, con descansos de 5 y uno largo de 15. Todo se puede cambiar.
- **Ramón te acompaña.** Lee, estudia o trabaja contigo, y entre sesiones sorprende con otras poses y fondos.
- **El tiempo siempre es correcto.** Aunque cierres la app o bloquees el teléfono.
- **Avisos y pantalla de bloqueo.** Te dice cuándo descansar y cuándo volver sin abrir la app.
- **Un rincón que crece.** Tus sesiones le ganan objetos para su casa: sala, recámara, cocina y patio.
- **Ropa por constancia.** Los días de racha desbloquean gorro, corbata, lentes y capa.
- **Progreso.** Horas de la semana, racha, retratos e historial.
- **Funciona sin cuenta ni internet.** La cuenta es opcional y solo guarda una copia de tu avance.
- **Para todos.** Modo noche, tamaño de letra del teléfono, lectores de pantalla y "reducir movimiento".

## Capturas

### Android

| Empezar | Su ropa | Progreso | De noche |
| :---: | :---: | :---: | :---: |
| <img src="diseno/capturas/android_empezar.png" width="200" alt="Elegir actividad y minutos en Android"> | <img src="diseno/capturas/android_ropa.png" width="200" alt="Ramón con corbata y lentes en Android"> | <img src="diseno/capturas/android_progreso.png" width="200" alt="Racha, horas de la semana y retratos en Android"> | <img src="diseno/capturas/android_noche.png" width="200" alt="Concentración en modo noche en Android"> |

### iPhone

| Empezar | Concentración | Su rincón | Progreso | De noche |
| :---: | :---: | :---: | :---: | :---: |
| <img src="diseno/capturas/iphone_empezar.png" width="160" alt="Elegir actividad y minutos en iPhone"> | <img src="diseno/capturas/iphone_foco.png" width="160" alt="Ramón lee durante una sesión en iPhone"> | <img src="diseno/capturas/iphone_rincon.png" width="160" alt="La sala de Ramón en iPhone"> | <img src="diseno/capturas/iphone_progreso.png" width="160" alt="Racha, horas de la semana y retratos en iPhone"> | <img src="diseno/capturas/iphone_noche.png" width="160" alt="Concentración en modo noche en iPhone"> |

## Cómo está hecha

Las reglas se escriben una sola vez en Kotlin. Las pantallas son nativas en cada teléfono.

| Carpeta | Qué contiene |
| --- | --- |
| [`sharedLogic`](sharedLogic) | Reglas, datos guardados y estado de las pantallas |
| [`sharedUI`](sharedUI) | Pantallas de Android, en Compose |
| [`androidApp`](androidApp) | App de Android: avisos, pantalla de bloqueo y Firebase |
| [`iosApp`](iosApp) | App de iPhone, en SwiftUI, con sus avisos, Live Activity y Firebase |
| [`diseno`](diseno) | Guía, pantallas de referencia y capturas |

### Arquitectura

`sharedLogic` sigue Clean Architecture y los principios SOLID. Las dependencias siempre apuntan hacia `dominio`:

```mermaid
flowchart LR
    A[Android<br>Compose] --> P[presentacion]
    I[iPhone<br>SwiftUI] --> P
    P --> C[casosdeuso]
    C --> D[dominio]
    T[datos] -. implementa sus interfaces .-> D
```

| Paquete | Qué hace |
| --- | --- |
| `dominio` | Modelos, reglas puras e interfaces. No depende de nadie. |
| `casosdeuso` | Acciones, como empezar, pausar o borrar la cuenta |
| `datos` | Guarda y lee la información |
| `presentacion` | Prepara el estado que dibuja cada pantalla |

El tiempo nunca se cuenta segundo a segundo. Se guarda **a qué hora termina cada tramo**, y lo que falta se calcula con el reloj.

### Tecnologías

| Para qué | Android | iPhone |
| --- | --- | --- |
| Pantallas | Compose Multiplatform | SwiftUI |
| Avisos | AlarmManager | UserNotifications |
| Pantalla de bloqueo | Notificación con contador | Live Activity |
| Cuenta y copia | Firebase Auth y Firestore | Firebase Auth y Firestore |
| Entrar con Google | Credential Manager | GoogleSignIn |

## Cómo correrla

### Necesitas

- Android Studio, con el SDK de Android 36
- JDK 17 o más nuevo
- Una Mac con Xcode, solo para iPhone (iOS 18.2 o más nuevo)
- Los dos archivos de [Firebase](#firebase): sin ellos, Android no compila y iPhone no abre

### Pasos

```bash
git clone https://github.com/mevi-and-my-monkey/PupFocus.git
cd PupFocus
```

**Android:** abre la carpeta en Android Studio y ejecuta `androidApp`, o usa:

```bash
./gradlew :androidApp:installDebug
```

**iPhone:** abre `iosApp/iosApp.xcodeproj` en Xcode, espera a que descargue las librerías, elige un simulador y toca Run. Para compilar sin abrir Xcode:

```bash
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build
```

## Firebase

Los archivos de configuración no están en el repositorio. Para usar tu propio proyecto:

1. Crea un proyecto en [Firebase](https://console.firebase.google.com).
2. Registra las dos apps: `com.mevi.pupfocus` en Android y `com.mevi.pupfocus.PupFocus` en iPhone.
3. En **Authentication**, activa **Correo electrónico/contraseña** y **Google**.
4. En Android, agrega la huella SHA-1 de tu computadora. La ves con `./gradlew :androidApp:signingReport`.
5. Crea la base de datos de **Firestore** y publica las reglas de [`firestore.rules`](firestore.rules).
6. Descarga los archivos y ponlos aquí:

   | Archivo | Carpeta |
   | --- | --- |
   | `google-services.json` | `androidApp/` |
   | `GoogleService-Info.plist` | `iosApp/iosApp/` |

7. Copia el `REVERSED_CLIENT_ID` de `GoogleService-Info.plist` en `ENLACE_DE_GOOGLE`, dentro de `iosApp/Configuration/Config.xcconfig`.

Descarga los archivos después de activar Google y agregar la huella; antes de eso salen incompletos.

## Pruebas

Las reglas compartidas se prueban en los dos sistemas:

```bash
./gradlew :sharedLogic:testAndroidHostTest :sharedLogic:iosSimulatorArm64Test
```

## Estado del proyecto

- [x] Concentración, descansos y avisos
- [x] Rincón, ropa, progreso e historial
- [x] Primeros pasos y ajustes
- [x] Tiempo en la pantalla de bloqueo
- [x] Poses y fondos de Ramón
- [x] Cuenta, copia y borrado con Firebase
- [ ] Publicar en Google Play
- [ ] Ladridos y bostezo de Ramón (por ahora suena el sonido del teléfono)
- [ ] Continuar con Apple
- [ ] Publicar en App Store

Las reglas, medidas y decisiones están en la [guía del proyecto](diseno/GUIA.md). Los pasos para la tienda, en [Publicar en Google Play](diseno/PUBLICAR.md).

## Privacidad

- Sin cuenta, la app guarda tu avance solo en tu teléfono. El respaldo del propio teléfono puede incluirlo.
- Con cuenta, se guarda una copia que solo tú puedes leer o cambiar desde la app.
- Puedes borrar la cuenta y su copia desde **Ajustes → Tu cuenta**.

---

<div align="center">

Hecha por [Mevi](https://github.com/mevi-and-my-monkey) y Ramón.

</div>
